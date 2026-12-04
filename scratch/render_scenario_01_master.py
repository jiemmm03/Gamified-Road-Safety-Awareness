import os
import math
import subprocess
import numpy as np
import cv2

FFMPEG_PATH = r"C:\Users\Lenovo\.local\bin\ffmpeg.exe"
DEMO_DIR = r"app/src/main/assets/demonstrations"
os.makedirs(DEMO_DIR, exist_ok=True)

WIDTH = 1280
HEIGHT = 720
FPS = 30
DURATION_SEC = 10.0
TOTAL_FRAMES = int(FPS * DURATION_SEC)

# Camera intrinsic matrix for 1280x720 perspective projection
K = np.array([
    [1050.0, 0.0, WIDTH / 2.0],
    [0.0, 1050.0, HEIGHT / 2.0],
    [0.0, 0.0, 1.0]
], dtype=np.float32)

def rot_matrix(roll, pitch, yaw):
    Rx = np.array([[1, 0, 0], [0, math.cos(pitch), -math.sin(pitch)], [0, math.sin(pitch), math.cos(pitch)]], dtype=np.float32)
    Ry = np.array([[math.cos(yaw), 0, math.sin(yaw)], [0, 1, 0], [-math.sin(yaw), 0, math.cos(yaw)]], dtype=np.float32)
    Rz = np.array([[math.cos(roll), -math.sin(roll), 0], [math.sin(roll), math.cos(roll), 0], [0, 0, 1]], dtype=np.float32)
    return Rz @ Ry @ Rx

def project(pts_world, cam_pos, cam_rot):
    rel = pts_world - cam_pos
    rel_cam = (cam_rot.T @ rel.T).T
    cam_coords = np.zeros_like(rel_cam)
    cam_coords[:, 0] = rel_cam[:, 0]
    cam_coords[:, 1] = -rel_cam[:, 1]
    cam_coords[:, 2] = rel_cam[:, 2]

    depths = cam_coords[:, 2]
    valid = depths > 0.3
    uv = np.zeros((len(pts_world), 2), dtype=np.int32)
    for i in range(len(pts_world)):
        if valid[i]:
            z = depths[i]
            u = int(K[0, 0] * (cam_coords[i, 0] / z) + K[0, 2])
            v = int(K[1, 1] * (cam_coords[i, 1] / z) + K[1, 2])
            uv[i] = [u, v]
        else:
            uv[i] = [-9999, -9999]
    return uv, valid, depths

def draw_3d_box(img, center, size, rot, color, cam_pos, cam_rot, outline_color=None):
    w, h, l = size[0]/2.0, size[1]/2.0, size[2]/2.0
    corners = np.array([
        [-w, -h, -l], [w, -h, -l], [w, h, -l], [-w, h, -l],
        [-w, -h,  l], [w, -h,  l], [w, h,  l], [-w, h,  l]
    ], dtype=np.float32)
    world_corners = (rot @ corners.T).T + center
    uv, valid, depths = project(world_corners, cam_pos, cam_rot)
    if np.sum(valid) < 4:
        return

    faces = [
        ([0, 1, 2, 3], [int(c * 0.72) for c in color]), # Front
        ([4, 5, 6, 7], [int(c * 0.96) for c in color]), # Back
        ([0, 4, 7, 3], [int(c * 0.82) for c in color]), # Left
        ([1, 5, 6, 2], [int(c * 0.88) for c in color]), # Right
        ([3, 2, 6, 7], [int(min(255, c * 1.08)) for c in color]), # Top (sunlit)
        ([0, 1, 5, 4], [int(c * 0.45) for c in color])  # Bottom
    ]
    face_depths = [(np.mean(depths[f[0]]), f[0], f[1]) for f in faces]
    face_depths.sort(key=lambda x: -x[0])

    for _, f_indices, f_col in face_depths:
        pts = uv[f_indices]
        if np.all(pts > -5000):
            cv2.fillPoly(img, [pts], f_col)
            if outline_color is not None:
                cv2.polylines(img, [pts], True, outline_color, 1, cv2.LINE_AA)

def draw_3d_wheel(img, center, radius, length, rot, cam_pos, cam_rot, wheel_rot_angle=0.0):
    half_l = length / 2.0
    segments = 12
    thetas = np.linspace(0, 2*math.pi, segments, endpoint=False)
    pts_left, pts_right = [], []
    for th in thetas:
        y = radius * math.cos(th)
        z = radius * math.sin(th)
        pts_left.append([-half_l, y, z])
        pts_right.append([half_l, y, z])
    
    pts_left = np.array(pts_left, dtype=np.float32)
    pts_right = np.array(pts_right, dtype=np.float32)
    w_left = (rot @ pts_left.T).T + center
    w_right = (rot @ pts_right.T).T + center
    
    uv_l, val_l, d_l = project(w_left, cam_pos, cam_rot)
    uv_r, val_r, d_r = project(w_right, cam_pos, cam_rot)
    
    if np.sum(val_l) >= 4 and np.sum(val_r) >= 4:
        # Tread cylinders
        for i in range(segments):
            next_i = (i + 1) % segments
            quad = np.array([uv_l[i], uv_r[i], uv_r[next_i], uv_l[next_i]])
            cv2.fillPoly(img, [quad], (25, 25, 28))
        
        # Outer sidewalls
        cv2.fillPoly(img, [uv_l], (18, 18, 20))
        cv2.fillPoly(img, [uv_r], (18, 18, 20))
        
        # Alloy Rim & Spokes on the visible face
        center_uv, val_c, _ = project(np.array([center]), cam_pos, cam_rot)
        if val_c[0]:
            cu, cv = center_uv[0]
            spokes = 5
            for s in range(spokes):
                sp_th = wheel_rot_angle + s * (2*math.pi / spokes)
                sp_pt = np.array([[half_l + 0.02, (radius * 0.72) * math.cos(sp_th), (radius * 0.72) * math.sin(sp_th)]], dtype=np.float32)
                sp_world = (rot @ sp_pt.T).T + center
                sp_uv, val_sp, _ = project(sp_world, cam_pos, cam_rot)
                if val_sp[0]:
                    cv2.line(img, (cu, cv), (sp_uv[0][0], sp_uv[0][1]), (210, 215, 220), 2, cv2.LINE_AA)
            # Hubcap center
            cv2.circle(img, (cu, cv), max(2, int(radius * 3.5)), (160, 165, 170), -1)

def draw_3d_car(img, pos, rot, steering_angle, wheel_rot_angle, brake_lights, cam_pos, cam_rot, body_color=(35, 75, 180)):
    # 1. Soft contact shadow on the road beneath the car
    shadow_pos = np.array([pos[0], 0.01, pos[2]], dtype=np.float32)
    draw_3d_box(img, shadow_pos, np.array([2.1, 0.02, 4.8]), np.eye(3), (18, 18, 22), cam_pos, cam_rot)

    # 2. Lower Chassis & Bumpers
    draw_3d_box(img, pos + rot @ np.array([0, 0.44, 0]), np.array([1.88, 0.52, 4.45]), rot, body_color, cam_pos, cam_rot, (20, 45, 100))
    
    # 3. Specular Hood & Trunk Highlights
    draw_3d_box(img, pos + rot @ np.array([0, 0.71, 1.2]), np.array([1.65, 0.04, 1.6]), rot, [min(255, c + 35) for c in body_color], cam_pos, cam_rot)
    draw_3d_box(img, pos + rot @ np.array([0, 0.71, -1.5]), np.array([1.65, 0.04, 1.1]), rot, [min(255, c + 30) for c in body_color], cam_pos, cam_rot)

    # 4. Passenger Cabin & Pillars
    draw_3d_box(img, pos + rot @ np.array([0, 0.98, -0.15]), np.array([1.48, 0.52, 2.35]), rot, [max(0, c - 20) for c in body_color], cam_pos, cam_rot, (15, 30, 70))
    
    # 5. Windshield & Rear Window (Glass with reflection)
    draw_3d_box(img, pos + rot @ np.array([0, 0.96, 0.92]), np.array([1.38, 0.44, 0.08]), rot @ rot_matrix(0, math.radians(-32), 0), (160, 185, 205), cam_pos, cam_rot)
    draw_3d_box(img, pos + rot @ np.array([0, 0.96, -1.22]), np.array([1.38, 0.44, 0.08]), rot @ rot_matrix(0, math.radians(32), 0), (145, 170, 190), cam_pos, cam_rot)
    
    # Side Windows
    draw_3d_box(img, pos + rot @ np.array([-0.73, 0.97, -0.15]), np.array([0.04, 0.42, 2.05]), rot, (130, 150, 170), cam_pos, cam_rot)
    draw_3d_box(img, pos + rot @ np.array([0.73, 0.97, -0.15]), np.array([0.04, 0.42, 2.05]), rot, (130, 150, 170), cam_pos, cam_rot)

    # 6. Active LED Taillights & Glowing Brake Lights
    tail_col = (0, 0, 255) if brake_lights else (0, 0, 130)
    draw_3d_box(img, pos + rot @ np.array([-0.74, 0.58, -2.22]), np.array([0.28, 0.16, 0.06]), rot, tail_col, cam_pos, cam_rot)
    draw_3d_box(img, pos + rot @ np.array([0.74, 0.58, -2.22]), np.array([0.28, 0.16, 0.06]), rot, tail_col, cam_pos, cam_rot)
    if brake_lights:
        # High-mount 3rd brake light on roof line
        draw_3d_box(img, pos + rot @ np.array([0.0, 1.20, -1.30]), np.array([0.48, 0.08, 0.04]), rot, (0, 0, 255), cam_pos, cam_rot)
        # Asphalt bloom reflection beneath tail
        bloom_pos = pos + rot @ np.array([0, 0.05, -2.5])
        b_uv, b_val, _ = project(np.array([bloom_pos]), cam_pos, cam_rot)
        if b_val[0]:
            bx, by = b_uv[0]
            if 0 <= bx < WIDTH and 0 <= by < HEIGHT:
                cv2.circle(img, (bx, by), 38, (0, 0, 120), -1)

    # 7. Headlights
    draw_3d_box(img, pos + rot @ np.array([-0.74, 0.52, 2.22]), np.array([0.26, 0.14, 0.06]), rot, (235, 245, 255), cam_pos, cam_rot)
    draw_3d_box(img, pos + rot @ np.array([0.74, 0.52, 2.22]), np.array([0.26, 0.14, 0.06]), rot, (235, 245, 255), cam_pos, cam_rot)

    # 8. Rotating Wheels (Rear & Front with Steering)
    rot_wheel_rear = rot @ rot_matrix(0, 0, -wheel_rot_angle)
    draw_3d_wheel(img, pos + rot @ np.array([-0.94, 0.33, -1.35]), 0.33, 0.22, rot_wheel_rear, cam_pos, cam_rot, wheel_rot_angle)
    draw_3d_wheel(img, pos + rot @ np.array([0.94, 0.33, -1.35]), 0.33, 0.22, rot_wheel_rear, cam_pos, cam_rot, wheel_rot_angle)

    rot_wheel_front = rot @ rot_matrix(0, steering_angle, -wheel_rot_angle)
    draw_3d_wheel(img, pos + rot @ np.array([-0.94, 0.33, 1.35]), 0.33, 0.22, rot_wheel_front, cam_pos, cam_rot, wheel_rot_angle)
    draw_3d_wheel(img, pos + rot @ np.array([0.94, 0.33, 1.35]), 0.33, 0.22, rot_wheel_front, cam_pos, cam_rot, wheel_rot_angle)

def draw_pedestrian_3d(img, pos, cam_pos, cam_rot, walk_cycle=0.0):
    """
    Renders an articulated 3D human pedestrian with realistic walking stride:
    - Head & neck with facial direction
    - Torso in casual shirt
    - Upper & lower alternating legs swinging in 3D gait cycle
    - Arms swinging counter-phase for natural motion
    """
    # 1. Soft contact shadow on crosswalk
    draw_3d_box(img, pos + np.array([0, 0.02, 0]), np.array([0.65, 0.02, 0.65]), np.eye(3), (25, 25, 30), cam_pos, cam_rot)

    # 2. Torso (casual red/orange shirt)
    draw_3d_box(img, pos + np.array([0, 1.25, 0]), np.array([0.44, 0.56, 0.26]), np.eye(3), (35, 80, 220), cam_pos, cam_rot, (20, 50, 140))

    # 3. Head & Hair
    draw_3d_box(img, pos + np.array([0, 1.68, 0]), np.array([0.24, 0.26, 0.24]), np.eye(3), (170, 195, 225), cam_pos, cam_rot)
    draw_3d_box(img, pos + np.array([0, 1.78, 0]), np.array([0.25, 0.10, 0.25]), np.eye(3), (25, 30, 40), cam_pos, cam_rot) # Hair

    # 4. Legs in Walking Motion (Alternating Stride)
    leg_stride = 0.32 * math.sin(walk_cycle)
    # Left Leg (dark blue trousers)
    draw_3d_box(img, pos + np.array([-0.13, 0.48, leg_stride]), np.array([0.16, 0.74, 0.18]), np.eye(3), (60, 50, 45), cam_pos, cam_rot)
    # Right Leg (dark blue trousers)
    draw_3d_box(img, pos + np.array([0.13, 0.48, -leg_stride]), np.array([0.16, 0.74, 0.18]), np.eye(3), (60, 50, 45), cam_pos, cam_rot)

    # 5. Shoes (white/grey sneakers)
    draw_3d_box(img, pos + np.array([-0.13, 0.08, leg_stride + 0.05]), np.array([0.16, 0.12, 0.26]), np.eye(3), (220, 225, 230), cam_pos, cam_rot)
    draw_3d_box(img, pos + np.array([0.13, 0.08, -leg_stride + 0.05]), np.array([0.16, 0.12, 0.26]), np.eye(3), (220, 225, 230), cam_pos, cam_rot)

    # 6. Arms swinging counter-phase to legs
    draw_3d_box(img, pos + np.array([-0.28, 1.15, -leg_stride * 0.8]), np.array([0.12, 0.50, 0.14]), np.eye(3), (35, 80, 220), cam_pos, cam_rot)
    draw_3d_box(img, pos + np.array([0.28, 1.15, leg_stride * 0.8]), np.array([0.12, 0.50, 0.14]), np.eye(3), (35, 80, 220), cam_pos, cam_rot)

def draw_road_environment(img, cam_pos, cam_rot, zebra_z=46.0):
    """
    Renders realistic Philippine city road with:
    - Daylight sky with sun haze
    - Asphalt road with worn texture
    - Sidewalks, concrete curbs, and vegetation
    - Distinct DPWH Zebra crosswalk markings and white stop line
    - Roadside utility poles, power lines, and pedestrian warning signs
    """
    # 1. Daylight Sky Gradient
    for y in range(int(HEIGHT * 0.46)):
        frac = y / (HEIGHT * 0.46)
        r = int(140 + frac * 45)
        g = int(195 + frac * 35)
        b = int(245 - frac * 30)
        cv2.line(img, (0, y), (WIDTH, y), (b, g, r), 1)

    # Distant Horizon Cityscape / Trees
    cv2.rectangle(img, (0, int(HEIGHT * 0.42)), (WIDTH, int(HEIGHT * 0.46)), (80, 120, 90), -1)

    road_w = 4.4
    z_start = -25.0
    z_end = 180.0

    # 2. Main Asphalt Surface
    road_corners = np.array([
        [-road_w, 0, z_start], [road_w, 0, z_start],
        [road_w, 0, z_end], [-road_w, 0, z_end]
    ], dtype=np.float32)
    uv_road, val_road, _ = project(road_corners, cam_pos, cam_rot)
    if np.all(val_road):
        cv2.fillPoly(img, [uv_road], (42, 44, 46))

    # 3. Concrete Curbs (Beveled)
    curb_w = 0.38
    curb_l = np.array([[-road_w - curb_w, 0.15, z_start], [-road_w, 0.15, z_start], [-road_w, 0.15, z_end], [-road_w - curb_w, 0.15, z_end]], dtype=np.float32)
    curb_r = np.array([[road_w, 0.15, z_start], [road_w + curb_w, 0.15, z_start], [road_w + curb_w, 0.15, z_end], [road_w, 0.15, z_end]], dtype=np.float32)
    uv_cl, val_cl, _ = project(curb_l, cam_pos, cam_rot)
    uv_cr, val_cr, _ = project(curb_r, cam_pos, cam_rot)
    if np.all(val_cl): cv2.fillPoly(img, [uv_cl], (165, 170, 175))
    if np.all(val_cr): cv2.fillPoly(img, [uv_cr], (165, 170, 175))

    # 4. Sidewalks
    sw_w = 2.8
    sw_l = np.array([[-road_w - curb_w - sw_w, 0.14, z_start], [-road_w - curb_w, 0.14, z_start], [-road_w - curb_w, 0.14, z_end], [-road_w - curb_w - sw_w, 0.14, z_end]], dtype=np.float32)
    sw_r = np.array([[road_w + curb_w, 0.14, z_start], [road_w + curb_w + sw_w, 0.14, z_start], [road_w + curb_w + sw_w, 0.14, z_end], [road_w + curb_w, 0.14, z_end]], dtype=np.float32)
    uv_sl, val_sl, _ = project(sw_l, cam_pos, cam_rot)
    uv_sr, val_sr, _ = project(sw_r, cam_pos, cam_rot)
    if np.all(val_sl): cv2.fillPoly(img, [uv_sl], (125, 130, 135))
    if np.all(val_sr): cv2.fillPoly(img, [uv_sr], (125, 130, 135))

    # 5. White Edge Lines
    line_w = 0.15
    for x_edge in [-road_w + 0.28, road_w - 0.28]:
        el = np.array([[x_edge - line_w/2, 0.01, z_start], [x_edge + line_w/2, 0.01, z_start], [x_edge + line_w/2, 0.01, z_end], [x_edge - line_w/2, 0.01, z_end]], dtype=np.float32)
        uv_el, val_el, _ = project(el, cam_pos, cam_rot)
        if np.all(val_el): cv2.fillPoly(img, [uv_el], (242, 242, 242))

    # 6. Yellow Center Dashes
    dash_cycle = 9.0
    for d_idx in range(-3, 20):
        dz_start = d_idx * dash_cycle
        dz_end = dz_start + 4.2
        dash_pts = np.array([
            [-0.10, 0.01, dz_start], [0.10, 0.01, dz_start],
            [0.10, 0.01, dz_end], [-0.10, 0.01, dz_end]
        ], dtype=np.float32)
        uv_dash, val_d, _ = project(dash_pts, cam_pos, cam_rot)
        if np.all(val_d):
            cv2.fillPoly(img, [uv_dash], (25, 210, 240)) # Yellow

    # 7. Roadside Utility Poles & Palm Trees
    pole_dist = 30.0
    for p_idx in range(-1, 6):
        pz = p_idx * pole_dist
        # Concrete Pole on right
        draw_3d_box(img, np.array([road_w + 1.8, 3.2, pz]), np.array([0.22, 6.4, 0.22]), np.eye(3), (130, 135, 140), cam_pos, cam_rot)
        draw_3d_box(img, np.array([road_w + 1.0, 6.1, pz]), np.array([1.8, 0.14, 0.14]), np.eye(3), (110, 115, 120), cam_pos, cam_rot)
        # Palm tree trunk & foliage on left
        draw_3d_box(img, np.array([-road_w - 2.2, 2.2, pz + 4]), np.array([0.38, 4.4, 0.38]), np.eye(3), (45, 65, 85), cam_pos, cam_rot)
        draw_3d_box(img, np.array([-road_w - 2.2, 4.8, pz + 4]), np.array([2.8, 2.2, 2.8]), np.eye(3), (35, 120, 50), cam_pos, cam_rot)

    # 8. Solid White Stop Line (4m before zebra crosswalk)
    stop_line = np.array([
        [-road_w, 0.02, zebra_z - 4.2], [road_w, 0.02, zebra_z - 4.2],
        [road_w, 0.02, zebra_z - 3.7], [-road_w, 0.02, zebra_z - 3.7]
    ], dtype=np.float32)
    uv_sl, val_sl, _ = project(stop_line, cam_pos, cam_rot)
    if np.all(val_sl):
        cv2.fillPoly(img, [uv_sl], (250, 250, 250))

    # 9. Marked Zebra Crossing Stripes
    num_stripes = 11
    stripe_w = 0.58
    for s in range(num_stripes):
        sx = -road_w + 0.35 + s * 0.75
        stripe = np.array([
            [sx, 0.02, zebra_z - 1.8], [sx + stripe_w, 0.02, zebra_z - 1.8],
            [sx + stripe_w, 0.02, zebra_z + 1.8], [sx, 0.02, zebra_z + 1.8]
        ], dtype=np.float32)
        uv_st, val_st, _ = project(stripe, cam_pos, cam_rot)
        if np.all(val_st):
            cv2.fillPoly(img, [uv_st], (250, 250, 250))

    # 10. Regulatory Pedestrian Crossing Sign on roadside post
    sign_z = zebra_z - 5.0
    draw_3d_box(img, np.array([road_w + 1.2, 1.2, sign_z]), np.array([0.08, 2.4, 0.08]), np.eye(3), (140, 145, 150), cam_pos, cam_rot)
    # Triangular / diamond warning sign
    draw_3d_box(img, np.array([road_w + 1.2, 2.6, sign_z]), np.array([0.75, 0.75, 0.06]), np.eye(3), (15, 205, 240), cam_pos, cam_rot)

def render_scenario_01(is_proper=True):
    mode_str = "proper" if is_proper else "wrong"
    filename = f"scenario_01_{mode_str}.mp4"
    filepath = os.path.join(DEMO_DIR, filename)
    default_path = os.path.join(DEMO_DIR, "scenario_01.mp4")

    # High quality H.264 MP4 with synthesized vehicle audio
    cmd = [
        FFMPEG_PATH, "-y", "-f", "rawvideo", "-vcodec", "rawvideo",
        "-s", f"{WIDTH}x{HEIGHT}", "-pix_fmt", "bgr24", "-r", str(FPS), "-i", "-",
        "-f", "lavfi", "-i", f"anoisesrc=d={DURATION_SEC}:c=pink:r=44100:a=0.02,lowpass=f=320,volume=1.4",
        "-c:v", "libx264", "-pix_fmt", "yuv420p", "-preset", "medium", "-crf", "20", "-r", str(FPS),
        "-c:a", "aac", "-b:a", "128k", "-movflags", "+faststart", filepath
    ]
    pipe = subprocess.Popen(cmd, stdin=subprocess.PIPE, stderr=subprocess.DEVNULL)

    car_z = 2.0
    car_x = 0.0
    initial_v_kmh = 35.0 if is_proper else 48.0
    v_kmh = initial_v_kmh
    wheel_rot = 0.0
    zebra_z = 46.0

    # Pedestrian starting position at curb: x=4.0m, walks across road to x=-3.8m
    ped_x = 4.0
    ped_walking = False

    for frame in range(TOTAL_FRAMES):
        t = frame / FPS
        dt = 1.0 / FPS

        brake_lights = False
        pitch = 0.0
        skid_marks = False

        if is_proper:
            # ─────────────────────────────────────────────────────────────
            # THE PROPER MANEUVER
            # ─────────────────────────────────────────────────────────────
            if t < 2.2:
                scene_idx = 1
                scene_name = "APPROACH: CRUISING DEFENSIVELY (35 KM/H)"
                action_text = "Approaching city intersection at 35 km/h. Scanning sidewalks and crosswalk ahead."
                v_kmh = 35.0
                ped_walking = False # Waiting at curb
            elif t < 4.2:
                scene_idx = 2
                scene_name = "HAZARD IDENTIFICATION: PEDESTRIAN AT CROSSWALK"
                action_text = "Pedestrian steps onto zebra crossing! Driver covers brake immediately."
                brake_lights = True
                pitch = -0.02 # Subtle forward suspension pitch
                v_kmh = max(18.0, v_kmh - 10.0 * dt)
                ped_walking = True
            elif t < 6.8:
                scene_idx = 3
                scene_name = "PROPER DRIVER MANEUVER: SMOOTH DECELERATION"
                action_text = "Controlled threshold braking applied. Brake lights brightly illuminate."
                brake_lights = True
                pitch = -0.04
                v_kmh = max(0.0, v_kmh - 16.0 * dt)
                ped_walking = True
            elif t < 8.5:
                scene_idx = 4
                scene_name = "SAFE STOP: YIELDING RIGHT OF WAY"
                action_text = "Full stop 4.2m before stop line. Pedestrian safely crosses traffic lane."
                brake_lights = True
                pitch = 0.0
                v_kmh = 0.0
                ped_walking = True
            else:
                scene_idx = 5
                scene_name = "SAFE OUTCOME: PROCEED ON CLEAR ROADWAY"
                action_text = "Crosswalk clear. Driver smoothly accelerates forward in compliance with R.A. 4136."
                brake_lights = False
                v_kmh = min(22.0, (t - 8.5) * 14.0)
                ped_walking = True
        else:
            # ─────────────────────────────────────────────────────────────
            # WHAT WENT WRONG
            # ─────────────────────────────────────────────────────────────
            if t < 2.5:
                scene_idx = 1
                scene_name = "UNSAFE APPROACH: EXCESS SPEED (48 KM/H)"
                action_text = "Vehicle speeding toward marked crosswalk without reducing speed or scanning."
                v_kmh = 48.0
                ped_walking = False
            elif t < 5.2:
                scene_idx = 2
                scene_name = "HAZARD OVERLOOKED: FAILURE TO YIELD"
                action_text = "Pedestrian enters crosswalk! Driver accelerates to beat the pedestrian."
                v_kmh = min(58.0, v_kmh + 6.0 * dt)
                ped_walking = True
            elif t < 7.6:
                scene_idx = 3
                scene_name = "UNSAFE PANIC REACTION: LATE WHEEL LOCKUP"
                action_text = "Late panic braking! ABS / tire skid lockup. Severe front nose dive."
                brake_lights = True
                pitch = -0.07
                v_kmh = max(12.0, v_kmh - 26.0 * dt)
                skid_marks = True
                ped_walking = True
            else:
                scene_idx = 4
                scene_name = "DANGEROUS OUTCOME: CROSSWALK OVERRUN"
                action_text = "Vehicle violently overshoots stop line into zebra crossing! Critical collision hazard."
                brake_lights = True
                v_kmh = 0.0
                ped_walking = True

        v_ms = v_kmh / 3.6
        car_z += v_ms * dt
        wheel_rot += (v_ms * dt) / 0.33

        # Articulated Pedestrian Walking Movement
        if ped_walking:
            # Pedestrian traverses across the road from x=4.0 to x=-3.5
            walk_progress = min(1.0, max(0.0, (t - 2.0) / 6.5))
            ped_x = 4.0 - walk_progress * 7.5
            walk_cycle = t * 10.0
        else:
            ped_x = 4.0
            walk_cycle = 0.0

        # Elevated 3/4 Tracking Camera: Smooth forward travel tracking the vehicle
        cam_x = -3.4
        cam_y = 3.1
        cam_z = -4.2 + 0.52 * car_z + (0.45 * t if is_proper and t >= 6.8 and t < 8.5 else 0.0)
        cam_pos = np.array([cam_x, cam_y, cam_z], dtype=np.float32)

        # Look-At pointing slightly ahead of vehicle and crosswalk
        target = np.array([0.2, 0.75, car_z + 4.2], dtype=np.float32)
        look_dir = target - cam_pos
        yaw = math.atan2(look_dir[0], look_dir[2])
        pitch_cam = -math.atan2(look_dir[1], math.hypot(look_dir[0], look_dir[2]))
        cam_rot = rot_matrix(0, pitch_cam, yaw)

        frame_img = np.zeros((HEIGHT, WIDTH, 3), dtype=np.uint8)
        draw_road_environment(frame_img, cam_pos, cam_rot, zebra_z=zebra_z)

        # Skid marks on pavement during panic lockup
        if skid_marks:
            for sx in [-0.85, 0.85]:
                draw_3d_box(frame_img, np.array([sx, 0.02, car_z - 1.2]), np.array([0.22, 0.02, 3.4]), np.eye(3), (20, 20, 24), cam_pos, cam_rot)

        # 3D Pedestrian Walking Across Crosswalk
        ped_pos = np.array([ped_x, 0.0, zebra_z], dtype=np.float32)
        draw_pedestrian_3d(frame_img, ped_pos, cam_pos, cam_rot, walk_cycle=walk_cycle)

        # 3D Moving Vehicle
        car_pos = np.array([car_x, 0.0, car_z], dtype=np.float32)
        car_rot = rot_matrix(0, pitch, 0.0)
        body_color = (165, 55, 30) if is_proper else (35, 35, 175) # Metallic Blue vs Crimson Red
        draw_3d_car(frame_img, car_pos, car_rot, 0.0, wheel_rot, brake_lights, cam_pos, cam_rot, body_color=body_color)

        # ─────────────────────────────────────────────────────────────────
        # CINEMATIC PROFESSIONAL AUTOMOTIVE HUD
        # ─────────────────────────────────────────────────────────────────
        # Top Header Bar
        top_bar = np.zeros((64, WIDTH, 3), dtype=np.uint8)
        top_bar[:] = (12, 22, 38)
        cv2.addWeighted(frame_img[0:64, 0:WIDTH], 0.25, top_bar, 0.75, 0, frame_img[0:64, 0:WIDTH])
        cv2.line(frame_img, (0, 64), (WIDTH, 64), (212, 166, 46), 1)

        # Mode Badge
        badge_color = (46, 125, 50) if is_proper else (40, 40, 198)
        cv2.rectangle(frame_img, (18, 12), (260, 52), badge_color, -1)
        badge_txt = "THE PROPER MANEUVER" if is_proper else "WHAT WENT WRONG"
        cv2.putText(frame_img, badge_txt, (28, 38), cv2.FONT_HERSHEY_DUPLEX, 0.52, (255, 255, 255), 1, cv2.LINE_AA)

        # Scenario Title & Statutory Citation
        cv2.putText(frame_img, "SCENARIO 01 — PEDESTRIAN CROSSING", (278, 30), cv2.FONT_HERSHEY_DUPLEX, 0.55, (255, 255, 255), 1, cv2.LINE_AA)
        cv2.putText(frame_img, "R.A. 4136 Art. III Sec. 42(c) • DPWH Pedestrian Crosswalk Priority", (278, 52), cv2.FONT_HERSHEY_DUPLEX, 0.40, (212, 166, 46), 1, cv2.LINE_AA)

        # Scene progression pill
        scene_bar = np.zeros((32, WIDTH, 3), dtype=np.uint8)
        scene_bar[:] = (8, 14, 24)
        cv2.addWeighted(frame_img[65:97, 0:WIDTH], 0.35, scene_bar, 0.65, 0, frame_img[65:97, 0:WIDTH])
        cv2.putText(frame_img, f"SCENE {scene_idx}/5 — {scene_name}", (22, 87), cv2.FONT_HERSHEY_DUPLEX, 0.44, (255, 220, 110), 1, cv2.LINE_AA)

        # Bottom Educational Action Ticker
        bottom_bar = np.zeros((56, WIDTH, 3), dtype=np.uint8)
        bottom_bar[:] = (10, 15, 22)
        cv2.addWeighted(frame_img[HEIGHT-56:HEIGHT, 0:WIDTH], 0.25, bottom_bar, 0.75, 0, frame_img[HEIGHT-56:HEIGHT, 0:WIDTH])
        cv2.line(frame_img, (0, HEIGHT-56), (WIDTH, HEIGHT-56), (212, 166, 46), 1)
        cv2.putText(frame_img, action_text, (24, HEIGHT - 22), cv2.FONT_HERSHEY_SIMPLEX, 0.52, (240, 245, 250), 1, cv2.LINE_AA)

        # Analog/Digital Speedometer Gauge (Bottom Right)
        gx, gy = WIDTH - 95, HEIGHT - 75
        cv2.circle(frame_img, (gx, gy), 46, (15, 25, 42), -1)
        cv2.circle(frame_img, (gx, gy), 46, (212, 166, 46), 2)
        cv2.putText(frame_img, f"{int(v_kmh)}", (gx - 20, gy + 8), cv2.FONT_HERSHEY_DUPLEX, 0.85, (255, 255, 255), 2, cv2.LINE_AA)
        cv2.putText(frame_img, "KM/H", (gx - 18, gy + 28), cv2.FONT_HERSHEY_DUPLEX, 0.38, (212, 166, 46), 1, cv2.LINE_AA)

        pipe.stdin.write(frame_img.tobytes())

    pipe.stdin.close()
    pipe.wait()

    if is_proper and os.path.exists(filepath):
        import shutil
        shutil.copyfile(filepath, default_path)

    print(f"--> [SCENARIO 01] Rendered {filename} ({TOTAL_FRAMES} frames @ 30 FPS).")

def main():
    print("==================================================================")
    print("PRODUCING MASTER SAMPLE SCENARIO 01 (PROPER & WRONG DEMONSTRATIONS)")
    print("==================================================================")
    render_scenario_01(is_proper=True)
    render_scenario_01(is_proper=False)
    print("==================================================================")
    print("SAMPLE SCENARIO 01 RENDERING COMPLETED")
    print("==================================================================")

if __name__ == "__main__":
    main()
