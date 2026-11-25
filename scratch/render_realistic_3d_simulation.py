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
FPS = 30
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
    # World: X=right, Y=up, Z=forward along road
    # Camera coords: X_c=right, Y_c=down, Z_c=forward
    rel = pts_world - cam_pos
    # Rotate by camera orientation
    rel_cam = (cam_rot.T @ rel.T).T
    # Invert Y for screen space (up -> down)
    cam_coords = np.zeros_like(rel_cam)
    cam_coords[:, 0] = rel_cam[:, 0]
    cam_coords[:, 1] = -rel_cam[:, 1]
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

def draw_polygon_3d(img, pts_3d, color, cam_pos, cam_rot, outline_color=None):
    uv, valid, _ = project(pts_3d, cam_pos, cam_rot)
    if np.all(valid):
        cv2.fillPoly(img, [uv], color)
        if outline_color is not None:
            cv2.polylines(img, [uv], True, outline_color, 1, cv2.LINE_AA)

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

def draw_3d_cylinder(img, center, radius, length, rot, color, cam_pos, cam_rot, segments=12, spokes=5, wheel_rot_angle=0.0):
    # Cylinder oriented along X axis (for car wheels)
    half_l = length / 2.0
    thetas = np.linspace(0, 2*math.pi, segments, endpoint=False)
    
    # Left and right circles
    pts_left = []
    pts_right = []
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
    
    if np.sum(val_l) >= segments//2 and np.sum(val_r) >= segments//2:
        # Tread quads
        for i in range(segments):
            next_i = (i + 1) % segments
            quad = np.array([uv_l[i], uv_r[i], uv_r[next_i], uv_l[next_i]])
            cv2.fillPoly(img, [quad], (35, 35, 35))
        
        # Outer face (rim & tire wall)
        cv2.fillPoly(img, [uv_l], (20, 20, 20))
        cv2.fillPoly(img, [uv_r], (20, 20, 20))
        # Silver alloy rim
        rim_radius = radius * 0.72
        pts_rim = []
        for th in thetas:
            y = rim_radius * math.cos(th)
            z = rim_radius * math.sin(th)
            pts_rim.append([half_l + 0.01, y, z])
        w_rim = (rot @ np.array(pts_rim, dtype=np.float32).T).T + center
        uv_rim, val_rim, _ = project(w_rim, cam_pos, cam_rot)
        if np.all(val_rim):
            cv2.fillPoly(img, [uv_rim], (190, 195, 200))
            # Rotating spokes
            center_uv, _, _ = project(np.array([center]), cam_pos, cam_rot)
            cu, cv = center_uv[0]
            for s in range(spokes):
                spoke_th = wheel_rot_angle + s * (2*math.pi / spokes)
                sp_pt = np.array([[half_l + 0.015, rim_radius * math.cos(spoke_th), rim_radius * math.sin(spoke_th)]], dtype=np.float32)
                sp_world = (rot @ sp_pt.T).T + center
                sp_uv, val_sp, _ = project(sp_world, cam_pos, cam_rot)
                if val_sp[0]:
                    cv2.line(img, (cu, cv), (sp_uv[0][0], sp_uv[0][1]), (40, 40, 40), 2, cv2.LINE_AA)

print("Core 3D engine initialized.")
