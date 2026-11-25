import os
import math
import subprocess
import numpy as np
import cv2

FFMPEG_PATH = r"C:\Users\Lenovo\.local\bin\ffmpeg.exe"
ASSETS_DIR = r"app/src/main/assets/demonstrations"
os.makedirs(ASSETS_DIR, exist_ok=True)

WIDTH = 1280
HEIGHT = 720
FPS = 24
DURATION_SEC = 10
TOTAL_FRAMES = FPS * DURATION_SEC

# Camera Matrix (Focal length ~950 for realistic 60 degree FOV)
K = np.array([
    [950.0, 0.0, WIDTH / 2.0],
    [0.0, 950.0, HEIGHT / 2.0],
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
    cam_coords[:, 1] = -rel_cam[:, 1] # Invert Y for screen coordinates
    cam_coords[:, 2] = rel_cam[:, 2]

    depths = cam_coords[:, 2]
    valid = depths > 0.4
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
        ([0, 1, 2, 3], [int(c * 0.70) for c in color]), # Back
        ([4, 5, 6, 7], [int(c * 0.95) for c in color]), # Front
        ([0, 4, 7, 3], [int(c * 0.80) for c in color]), # Left
        ([1, 5, 6, 2], [int(c * 0.85) for c in color]), # Right
        ([3, 2, 6, 7], [int(c * 1.00) for c in color]), # Top
        ([0, 1, 5, 4], [int(c * 0.50) for c in color])  # Bottom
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
    segments = 10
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
    
    uv_l, val_l, _ = project(w_left, cam_pos, cam_rot)
    uv_r, val_r, _ = project(w_right, cam_pos, cam_rot)
    
    if np.sum(val_l) >= 4 and np.sum(val_r) >= 4:
        for i in range(segments):
            next_i = (i + 1) % segments
            quad = np.array([uv_l[i], uv_r[i], uv_r[next_i], uv_l[next_i]])
            cv2.fillPoly(img, [quad], (30, 30, 30))
        
        cv2.fillPoly(img, [uv_l], (20, 20, 20))
        cv2.fillPoly(img, [uv_r], (20, 20, 20))
        
        # Draw rotating silver spokes to make wheel spin visually obvious
        center_uv, val_c, _ = project(np.array([center]), cam_pos, cam_rot)
        if val_c[0]:
            cu, cv = center_uv[0]
            spokes = 5
            for s in range(spokes):
                sp_th = wheel_rot_angle + s * (2*math.pi / spokes)
                sp_pt = np.array([[half_l + 0.01, (radius * 0.7) * math.cos(sp_th), (radius * 0.7) * math.sin(sp_th)]], dtype=np.float32)
                sp_world = (rot @ sp_pt.T).T + center
                sp_uv, val_sp, _ = project(sp_world, cam_pos, cam_rot)
                if val_sp[0]:
                    cv2.line(img, (cu, cv), (sp_uv[0][0], sp_uv[0][1]), (180, 185, 190), 2, cv2.LINE_AA)

def draw_3d_car(img, pos, rot, steering_angle, wheel_rot_angle, brake_lights, turn_signal, cam_pos, cam_rot, body_color=(25, 65, 160)):
    # 1. Lower chassis body
    draw_3d_box(img, pos + rot @ np.array([0, 0.45, 0]), np.array([1.8, 0.55, 4.4]), rot, body_color, cam_pos, cam_rot, (15, 35, 90))
    # 2. Upper cabin greenhouse
    draw_3d_box(img, pos + rot @ np.array([0, 0.95, -0.2]), np.array([1.45, 0.50, 2.3]), rot, (40, 75, 175), cam_pos, cam_rot, (20, 40, 100))
    # 3. Windshield glass (tinted light blue)
    draw_3d_box(img, pos + rot @ np.array([0, 0.92, 0.9]), np.array([1.35, 0.42, 0.08]), rot @ rot_matrix(0, math.radians(-35), 0), (140, 160, 180), cam_pos, cam_rot)
    # 4. Rear windshield glass
    draw_3d_box(img, pos + rot @ np.array([0, 0.92, -1.3]), np.array([1.35, 0.42, 0.08]), rot @ rot_matrix(0, math.radians(35), 0), (130, 150, 170), cam_pos, cam_rot)
    
    # 5. Dual Glowing LED Brake Lights on rear corners
    light_col = (0, 0, 255) if brake_lights else (0, 0, 110)
    draw_3d_box(img, pos + rot @ np.array([-0.72, 0.55, -2.18]), np.array([0.28, 0.14, 0.06]), rot, light_col, cam_pos, cam_rot)
    draw_3d_box(img, pos + rot @ np.array([0.72, 0.55, -2.18]), np.array([0.28, 0.14, 0.06]), rot, light_col, cam_pos, cam_rot)
    if brake_lights:
        # High mount 3rd brake light
        draw_3d_box(img, pos + rot @ np.array([0.0, 1.15, -1.35]), np.array([0.45, 0.06, 0.04]), rot, (0, 0, 255), cam_pos, cam_rot)
    
    # 6. Front Xenon Headlights
    draw_3d_box(img, pos + rot @ np.array([-0.72, 0.50, 2.18]), np.array([0.26, 0.12, 0.06]), rot, (230, 240, 255), cam_pos, cam_rot)
    draw_3d_box(img, pos + rot @ np.array([0.72, 0.50, 2.18]), np.array([0.26, 0.12, 0.06]), rot, (230, 240, 255), cam_pos, cam_rot)

    # 7. Four Rotating 3D Wheels
    # Rear Wheels
    rot_wheel_rear = rot @ rot_matrix(0, 0, -wheel_rot_angle)
    draw_3d_wheel(img, pos + rot @ np.array([-0.92, 0.32, -1.35]), 0.32, 0.22, rot_wheel_rear, cam_pos, cam_rot, wheel_rot_angle)
    draw_3d_wheel(img, pos + rot @ np.array([0.92, 0.32, -1.35]), 0.32, 0.22, rot_wheel_rear, cam_pos, cam_rot, wheel_rot_angle)
    # Front Steerable Wheels
    rot_wheel_front = rot @ rot_matrix(0, steering_angle, -wheel_rot_angle)
    draw_3d_wheel(img, pos + rot @ np.array([-0.92, 0.32, 1.35]), 0.32, 0.22, rot_wheel_front, cam_pos, cam_rot, wheel_rot_angle)
    draw_3d_wheel(img, pos + rot @ np.array([0.92, 0.32, 1.35]), 0.32, 0.22, rot_wheel_front, cam_pos, cam_rot, wheel_rot_angle)

def draw_pedestrian_3d(img, pos, cam_pos, cam_rot, walk_cycle=0.0):
    # Head
    draw_3d_box(img, pos + np.array([0, 1.62, 0]), np.array([0.22, 0.25, 0.22]), np.eye(3), (170, 190, 220), cam_pos, cam_rot)
    # Torso (yellow/blue shirt)
    draw_3d_box(img, pos + np.array([0, 1.20, 0]), np.array([0.42, 0.55, 0.26]), np.eye(3), (40, 130, 220), cam_pos, cam_rot)
    # Legs with walk stride
    leg_offset = 0.22 * math.sin(walk_cycle)
    draw_3d_box(img, pos + np.array([-0.12, 0.45, leg_offset]), np.array([0.16, 0.70, 0.18]), np.eye(3), (60, 60, 80), cam_pos, cam_rot)
    draw_3d_box(img, pos + np.array([0.12, 0.45, -leg_offset]), np.array([0.16, 0.70, 0.18]), np.eye(3), (60, 60, 80), cam_pos, cam_rot)

def draw_road_environment(img, car_z, cam_pos, cam_rot, is_rain=False, is_night=False, has_zebra=False, zebra_z=45.0, has_traffic_light=False, light_color="green"):
    # Sky Background
    if is_night:
        cv2.rectangle(img, (0, 0), (WIDTH, int(HEIGHT * 0.45)), (15, 20, 30), -1)
    elif is_rain:
        cv2.rectangle(img, (0, 0), (WIDTH, int(HEIGHT * 0.45)), (110, 120, 130), -1)
    else:
        # Sky gradient
        for y in range(int(HEIGHT * 0.45)):
            frac = y / (HEIGHT * 0.45)
            col = (int(235 - frac*40), int(200 - frac*30), int(140 + frac*40))
            cv2.line(img, (0, y), (WIDTH, y), col, 1)

    # Road Plane Geometry (-20m behind to +150m ahead)
    road_w = 4.2 # half-width (8.4m total road)
    z_start = math.floor(car_z - 20)
    z_end = math.ceil(car_z + 140)

    # Asphalt Surface
    road_corners = np.array([
        [-road_w, 0, z_start], [road_w, 0, z_start],
        [road_w, 0, z_end], [-road_w, 0, z_end]
    ], dtype=np.float32)
    uv_road, val_road, _ = project(road_corners, cam_pos, cam_rot)
    asphalt_col = (40, 42, 45) if not is_rain else (25, 27, 30)
    if np.all(val_road):
        cv2.fillPoly(img, [uv_road], asphalt_col)

    # Curbs (Left & Right)
    curb_w = 0.35
    curb_l = np.array([[-road_w - curb_w, 0.12, z_start], [-road_w, 0.12, z_start], [-road_w, 0.12, z_end], [-road_w - curb_w, 0.12, z_end]], dtype=np.float32)
    curb_r = np.array([[road_w, 0.12, z_start], [road_w + curb_w, 0.12, z_start], [road_w + curb_w, 0.12, z_end], [road_w, 0.12, z_end]], dtype=np.float32)
    uv_cl, val_cl, _ = project(curb_l, cam_pos, cam_rot)
    uv_cr, val_cr, _ = project(curb_r, cam_pos, cam_rot)
    if np.all(val_cl): cv2.fillPoly(img, [uv_cl], (160, 165, 170))
    if np.all(val_cr): cv2.fillPoly(img, [uv_cr], (160, 165, 170))

    # Solid White Edge Lines
    line_w = 0.14
    for x_edge in [-road_w + 0.25, road_w - 0.25]:
        el = np.array([[x_edge - line_w/2, 0.01, z_start], [x_edge + line_w/2, 0.01, z_start], [x_edge + line_w/2, 0.01, z_end], [x_edge - line_w/2, 0.01, z_end]], dtype=np.float32)
        uv_el, val_el, _ = project(el, cam_pos, cam_rot)
        if np.all(val_el): cv2.fillPoly(img, [uv_el], (240, 240, 240))

    # Moving Dashed Yellow Center Line (Length 3.5m, Gap 5.5m)
    dash_cycle = 9.0
    first_dash_idx = int(z_start // dash_cycle)
    last_dash_idx = int(z_end // dash_cycle)
    for d_idx in range(first_dash_idx, last_dash_idx + 1):
        dz_start = d_idx * dash_cycle
        dz_end = dz_start + 3.8
        dash_pts = np.array([
            [-0.10, 0.01, dz_start], [0.10, 0.01, dz_start],
            [0.10, 0.01, dz_end], [-0.10, 0.01, dz_end]
        ], dtype=np.float32)
        uv_dash, val_d, _ = project(dash_pts, cam_pos, cam_rot)
        if np.all(val_d):
            cv2.fillPoly(img, [uv_dash], (25, 205, 235)) # Yellow

    # Roadside Lamp Posts & Palm Trees passing by
    pole_dist = 28.0
    first_pole_idx = int(z_start // pole_dist)
    last_pole_idx = int(z_end // pole_dist)
    for p_idx in range(first_pole_idx, last_pole_idx + 1):
        pz = p_idx * pole_dist
        # Right side post
        draw_3d_box(img, np.array([road_w + 1.2, 3.0, pz]), np.array([0.16, 6.0, 0.16]), np.eye(3), (120, 125, 130), cam_pos, cam_rot)
        draw_3d_box(img, np.array([road_w + 0.4, 5.8, pz]), np.array([1.6, 0.12, 0.12]), np.eye(3), (120, 125, 130), cam_pos, cam_rot)
        # Left side tree
        draw_3d_box(img, np.array([-road_w - 2.0, 2.0, pz]), np.array([0.4, 4.0, 0.4]), np.eye(3), (40, 60, 90), cam_pos, cam_rot)
        draw_3d_box(img, np.array([-road_w - 2.0, 4.5, pz]), np.array([2.5, 2.5, 2.5]), np.eye(3), (30, 110, 45), cam_pos, cam_rot)

    # Pedestrian Zebra Crosswalk
    if has_zebra:
        # Stop limit line 4.0m before crosswalk
        stop_line = np.array([[-road_w, 0.02, zebra_z - 4.5], [road_w, 0.02, zebra_z - 4.5], [road_w, 0.02, zebra_z - 4.1], [-road_w, 0.02, zebra_z - 4.1]], dtype=np.float32)
        uv_sl, val_sl, _ = project(stop_line, cam_pos, cam_rot)
        if np.all(val_sl): cv2.fillPoly(img, [uv_sl], (245, 245, 245))

        # Zebra stripes
        num_stripes = 10
        stripe_w = 0.55
        for s in range(num_stripes):
            sx = -road_w + 0.4 + s * 0.8
            stripe = np.array([[sx, 0.02, zebra_z - 1.6], [sx + stripe_w, 0.02, zebra_z - 1.6], [sx + stripe_w, 0.02, zebra_z + 1.6], [sx, 0.02, zebra_z + 1.6]], dtype=np.float32)
            uv_st, val_st, _ = project(stripe, cam_pos, cam_rot)
            if np.all(val_st): cv2.fillPoly(img, [uv_st], (245, 245, 245))

    # Overhead Traffic Light Gantry
    if has_traffic_light:
        gantry_z = 50.0
        # Mast post and horizontal boom
        draw_3d_box(img, np.array([road_w + 1.2, 3.5, gantry_z]), np.array([0.25, 7.0, 0.25]), np.eye(3), (70, 75, 80), cam_pos, cam_rot)
        draw_3d_box(img, np.array([0.0, 6.5, gantry_z]), np.array([road_w * 2 + 2.5, 0.25, 0.25]), np.eye(3), (70, 75, 80), cam_pos, cam_rot)
        # Signal head housing
        draw_3d_box(img, np.array([0.0, 5.6, gantry_z]), np.array([0.45, 1.3, 0.3]), np.eye(3), (25, 25, 25), cam_pos, cam_rot)
        # Signal lamps
        red_col = (0, 0, 255) if light_color == "red" else (0, 0, 60)
        amber_col = (0, 190, 255) if light_color == "amber" else (0, 60, 80)
        green_col = (0, 255, 100) if light_color == "green" else (0, 60, 20)
        draw_3d_box(img, np.array([0.0, 6.0, gantry_z - 0.16]), np.array([0.24, 0.24, 0.04]), np.eye(3), red_col, cam_pos, cam_rot)
        draw_3d_box(img, np.array([0.0, 5.6, gantry_z - 0.16]), np.array([0.24, 0.24, 0.04]), np.eye(3), amber_col, cam_pos, cam_rot)
        draw_3d_box(img, np.array([0.0, 5.2, gantry_z - 0.16]), np.array([0.24, 0.24, 0.04]), np.eye(3), green_col, cam_pos, cam_rot)

print("Environment and actor rendering modules ready.")

def render_scenario_video(scenario_num, is_proper=True):
    mode_str = "proper" if is_proper else "wrong"
    output_filename = f"scenario_{scenario_num:02d}_{mode_str}.mp4"
    output_mp4 = os.path.join(ASSETS_DIR, output_filename)
    
    # Also save the proper maneuver as the default scenario_XX.mp4 for seamless compatibility
    default_mp4 = os.path.join(ASSETS_DIR, f"scenario_{scenario_num:02d}.mp4")

    print(f"--> [SCENARIO {scenario_num:02d}] Rendering 3D Animation: mode={mode_str} -> {output_filename}")

    # FFmpeg pipe
    cmd = [
        FFMPEG_PATH,
        "-y",
        "-f", "rawvideo",
        "-vcodec", "rawvideo",
        "-s", f"{WIDTH}x{HEIGHT}",
        "-pix_fmt", "bgr24",
        "-r", str(FPS),
        "-i", "-",
        "-f", "lavfi",
        "-i", f"anoisesrc=d={DURATION_SEC}:c=pink:r=44100:a=0.02,lowpass=f=350,volume=1.5",
        "-c:v", "libx264",
        "-pix_fmt", "yuv420p",
        "-preset", "ultrafast",
        "-r", str(FPS),
        "-c:a", "aac",
        "-b:a", "96k",
        "-movflags", "+faststart",
        output_mp4
    ]

    pipe = subprocess.Popen(cmd, stdin=subprocess.PIPE, stderr=subprocess.DEVNULL)

    # Initial physical conditions
    car_x = 0.0
    car_z = 0.0
    initial_v_kmh = 55.0 if scenario_num != 9 else 45.0 # km/h
    v_kmh = initial_v_kmh
    wheel_rot = 0.0

    is_rain = scenario_num in [5, 13, 16, 20]
    is_night = scenario_num in [12, 14]
    has_zebra = scenario_num in [1, 9, 18]
    zebra_z = 45.0
    has_traffic_light = scenario_num in [2, 20]

    for frame in range(TOTAL_FRAMES):
        t = frame / FPS
        dt = 1.0 / FPS

        # 5-SCENE PROGRESSION DYNAMICS
        # Scene 1: Approach (0s - 2.5s)
        # Scene 2: Hazard (2.5s - 4.5s)
        # Scene 3: Driver Response (4.5s - 7.0s)
        # Scene 4: Vehicle Reaction (7.0s - 9.0s)
        # Scene 5: Final Outcome (9.0s - 10.0s)

        brake_lights = False
        steering = 0.0
        pitch = 0.0

        if is_proper:
            # THE PROPER MANEUVER: Progressive braking, safe stop or controlled maneuver
            if t < 2.5:
                scene_name = "SCENE 1: APPROACH"
                action_text = "Cruising defensively at target speed. Scanning corridor."
                v_kmh = initial_v_kmh
            elif t < 4.5:
                scene_name = "SCENE 2: HAZARD DETECTED"
                action_text = "Hazard recognized ahead! Driver pre-charges brakes."
                brake_lights = True
                pitch = -0.02
                v_kmh = max(20.0, v_kmh - 18.0 * dt)
            elif t < 7.5:
                scene_name = "SCENE 3: PROPER DRIVER MANEUVER"
                action_text = "Progressive threshold braking applied. Brake lights illuminate."
                brake_lights = True
                pitch = -0.04
                v_kmh = max(0.0, v_kmh - 22.0 * dt)
                if scenario_num in [6, 7, 17, 19]:
                    # Lane change maneuver
                    car_x += 0.45 * dt
                    steering = 0.06
            else:
                scene_name = "SCENE 4/5: SAFE CONTROLLED OUTCOME"
                action_text = "Safe stop achieved. Right-of-way yielded. Zero conflict."
                brake_lights = True
                v_kmh = 0.0
        else:
            # WHAT WENT WRONG: Aggressive acceleration, failing to yield, dangerous swerve
            if t < 2.5:
                scene_name = "SCENE 1: APPROACH"
                action_text = "Cruising without adequate following distance."
                v_kmh = initial_v_kmh
            elif t < 5.0:
                scene_name = "SCENE 2: HAZARD OVERLOOKED"
                action_text = "Driver fails to anticipate hazard! Accelerating into dilemma zone."
                v_kmh = min(75.0, v_kmh + 10.0 * dt)
            elif t < 7.5:
                scene_name = "SCENE 3: UNSAFE PANIC RESPONSE"
                action_text = "Late panic reaction! Abrupt violent swerve and wheel lockup."
                brake_lights = True
                pitch = -0.06
                steering = -0.15 if t < 6.2 else 0.12 # Violent swerve
                car_x += (1.2 if t < 6.2 else -0.8) * dt
                v_kmh = max(10.0, v_kmh - 35.0 * dt)
            else:
                scene_name = "SCENE 4/5: DANGEROUS OUTCOME"
                action_text = "Critical hazard! Stop line overshoot and near-collision."
                brake_lights = True
                v_kmh = 0.0

        # Physical translation update
        v_ms = v_kmh / 3.6
        car_z += v_ms * dt
        wheel_rot += (v_ms * dt) / 0.32

        # Camera chase position (5.8m behind car, 2.3m elevation)
        cam_pos = np.array([car_x * 0.7, 2.35, car_z - 5.8], dtype=np.float32)
        cam_rot = rot_matrix(0, math.radians(-7), 0)

        # Vehicle position and body orientation
        car_pos = np.array([car_x, 0.0, car_z], dtype=np.float32)
        car_rot = rot_matrix(0, pitch, steering * 0.5)

        # Frame Buffer
        frame_img = np.zeros((HEIGHT, WIDTH, 3), dtype=np.uint8)

        # 1. Render 3D Road Environment
        light_col = "green" if t < 2.5 else ("amber" if t < 5.5 else "red")
        draw_road_environment(
            frame_img, car_z, cam_pos, cam_rot,
            is_rain=is_rain, is_night=is_night,
            has_zebra=has_zebra, zebra_z=zebra_z,
            has_traffic_light=has_traffic_light, light_color=light_col
        )

        # 2. Render Scenario Hazard Actors
        if scenario_num == 1:
            # Pedestrian crossing
            ped_x = 3.6 - (1.1 * t)
            draw_pedestrian_3d(frame_img, np.array([ped_x, 0, zebra_z]), cam_pos, cam_rot, walk_cycle=t * 8.0)
        elif scenario_num == 3 or scenario_num == 10:
            # Motorcycle filtering alongside
            moto_z = car_z + 1.5 - (0.4 * t if is_proper else -1.2 * t)
            draw_3d_box(frame_img, np.array([-1.9, 0.6, moto_z]), np.array([0.6, 1.2, 1.9]), np.eye(3), (180, 40, 40), cam_pos, cam_rot)
        elif scenario_num == 4:
            # Lead SUV braking ahead
            lead_z = 35.0 + (0.5 * car_z if t > 3.0 else car_z + 25.0)
            lead_brakes = t > 3.0
            draw_3d_car(frame_img, np.array([0, 0, lead_z]), np.eye(3), 0, wheel_rot*0.8, lead_brakes, False, cam_pos, cam_rot, (220, 225, 230))
        elif scenario_num == 6:
            # Construction barricades
            draw_3d_box(frame_img, np.array([1.8, 0.6, 50.0]), np.array([1.5, 1.2, 0.4]), np.eye(3), (30, 140, 240), cam_pos, cam_rot)
        elif scenario_num == 7:
            # Ambulance overtaking
            amb_z = car_z - 8.0 + (4.5 * t)
            amb_strobe = int(t * 8) % 2 == 0
            amb_col = (0, 0, 255) if amb_strobe else (255, 100, 0)
            draw_3d_box(frame_img, np.array([-2.2, 1.1, amb_z]), np.array([1.8, 1.8, 4.8]), np.eye(3), (240, 240, 245), cam_pos, cam_rot)
            draw_3d_box(frame_img, np.array([-2.2, 2.1, amb_z]), np.array([0.8, 0.25, 0.3]), np.eye(3), amb_col, cam_pos, cam_rot)

        # 3. Render 3D Ego Vehicle (Active physical motion & wheel rotation)
        draw_3d_car(frame_img, car_pos, car_rot, steering, wheel_rot, brake_lights, False, cam_pos, cam_rot, (25, 65, 160))

        # 4. Telemetry & Educational HUD Overlay
        # Header Badge: Proper vs Hazard
        badge_bg = (50, 150, 50) if is_proper else (40, 40, 200)
        cv2.rectangle(frame_img, (20, 20), (380, 55), badge_bg, -1)
        badge_title = f"3D DEMO #{scenario_num:02d}: THE PROPER MANEUVER" if is_proper else f"3D HAZARD #{scenario_num:02d}: WHAT WENT WRONG"
        cv2.putText(frame_img, badge_title, (30, 44), cv2.FONT_HERSHEY_DUPLEX, 0.50, (255, 255, 255), 1, cv2.LINE_AA)

        # Scene Indicator (Scene 1 to Scene 5)
        cv2.rectangle(frame_img, (20, 65), (280, 92), (20, 20, 20), -1)
        cv2.putText(frame_img, scene_name, (28, 84), cv2.FONT_HERSHEY_DUPLEX, 0.45, (255, 215, 0), 1, cv2.LINE_AA)

        # Action Caption Banner
        cv2.rectangle(frame_img, (0, HEIGHT - 55), (WIDTH, HEIGHT), (10, 10, 15), -1)
        cv2.putText(frame_img, action_text, (WIDTH // 2 - 320, HEIGHT - 22), cv2.FONT_HERSHEY_SIMPLEX, 0.60, (245, 245, 245), 1, cv2.LINE_AA)

        # Speedometer Dial
        cv2.rectangle(frame_img, (WIDTH - 180, 20), (WIDTH - 20, 90), (15, 20, 28), -1)
        cv2.putText(frame_img, f"{int(v_kmh)}", (WIDTH - 150, 62), cv2.FONT_HERSHEY_DUPLEX, 1.2, (255, 255, 255), 2, cv2.LINE_AA)
        cv2.putText(frame_img, "KM/H", (WIDTH - 75, 60), cv2.FONT_HERSHEY_SIMPLEX, 0.45, (255, 215, 0), 1, cv2.LINE_AA)

        pipe.stdin.write(frame_img.tobytes())

    pipe.stdin.close()
    pipe.wait()

    # If proper, duplicate to default scenario_XX.mp4 for baseline player compatibility
    if is_proper and os.path.exists(output_mp4):
        import shutil
        shutil.copyfile(output_mp4, default_mp4)

    print(f"--> [SCENARIO {scenario_num:02d}] Done rendering {output_filename} ({os.path.getsize(output_mp4)} bytes)")

def batch_render_all_scenarios():
    print("=================================================================")
    print("STARTING 3D VEHICLE SIMULATION BATCH RENDER (20 PROPER + 20 WRONG)")
    print("=================================================================")
    for s_num in range(1, 21):
        # 1. Render The Proper Maneuver
        render_scenario_video(s_num, is_proper=True)
        # 2. Render What Went Wrong
        render_scenario_video(s_num, is_proper=False)
    print("=================================================================")
    print("ALL 40 3D SIMULATION DEMONSTRATION VIDEOS SUCCESSFULLY PRODUCED")
    print("=================================================================")

if __name__ == "__main__":
    batch_render_all_scenarios()
