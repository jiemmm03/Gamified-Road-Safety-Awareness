import os
import math
import subprocess
import numpy as np
import cv2

FFMPEG_PATH = r"C:\Users\Lenovo\.local\bin\ffmpeg.exe"
OUTPUT_DIR = r"scratch/test_renders"
os.makedirs(OUTPUT_DIR, exist_ok=True)

WIDTH = 1280
HEIGHT = 720
FPS = 30
DURATION_SEC = 10
TOTAL_FRAMES = FPS * DURATION_SEC

# Camera Intrinsics
K = np.array([
    [900.0, 0.0, WIDTH / 2.0],
    [0.0, 900.0, HEIGHT / 2.0],
    [0.0, 0.0, 1.0]
], dtype=np.float32)

def rot_matrix(roll, pitch, yaw):
    # Angles in radians
    Rx = np.array([[1, 0, 0], [0, math.cos(pitch), -math.sin(pitch)], [0, math.sin(pitch), math.cos(pitch)]], dtype=np.float32)
    Ry = np.array([[math.cos(yaw), 0, math.sin(yaw)], [0, 1, 0], [-math.sin(yaw), 0, math.cos(yaw)]], dtype=np.float32)
    Rz = np.array([[math.cos(roll), -math.sin(roll), 0], [math.sin(roll), math.cos(roll), 0], [0, 0, 1]], dtype=np.float32)
    return Rz @ Ry @ Rx

def project_3d_points(pts_world, cam_pos, cam_rot):
    # pts_world: (N, 3)
    # Translate relative to camera
    translated = pts_world - cam_pos
    # Rotate by camera orientation
    cam_coords = (cam_rot.T @ translated.T).T
    
    # Filter points in front of camera (Z > 0.5)
    valid_mask = cam_coords[:, 2] > 0.5
    
    # Perspective projection
    uv = np.zeros((len(pts_world), 2), dtype=np.int32)
    for i in range(len(pts_world)):
        if valid_mask[i]:
            x = cam_coords[i, 0]
            y = cam_coords[i, 1]
            z = cam_coords[i, 2]
            u = int(K[0, 0] * (x / z) + K[0, 2])
            v = int(K[1, 1] * (y / z) + K[1, 2])
            uv[i] = [u, v]
        else:
            uv[i] = [-9999, -9999]
    return uv, valid_mask, cam_coords[:, 2]

def draw_3d_box(img, center, size, rot, cam_pos, cam_rot, color, fill_color=None):
    # center: (x, y, z), size: (w, h, l) where w=x, h=y, l=z
    w, h, l = size[0]/2, size[1]/2, size[2]/2
    corners = np.array([
        [-w, -h, -l], [w, -h, -l], [w, h, -l], [-w, h, -l],
        [-w, -h,  l], [w, -h,  l], [w, h,  l], [-w, h,  l]
    ], dtype=np.float32)
    # Rotate corners
    rotated = (rot @ corners.T).T + center
    uv, valid, depths = project_3d_points(rotated, cam_pos, cam_rot)
    
    if np.sum(valid) < 4:
        return

    # Faces defined by corner indices
    faces = [
        ([0, 1, 2, 3], (color[0]*0.7, color[1]*0.7, color[2]*0.7)), # Back
        ([4, 5, 6, 7], (color[0], color[1], color[2])),             # Front
        ([0, 4, 7, 3], (color[0]*0.8, color[1]*0.8, color[2]*0.8)), # Left
        ([1, 5, 6, 2], (color[0]*0.85, color[1]*0.85, color[2]*0.85)), # Right
        ([3, 2, 6, 7], (color[0]*0.95, color[1]*0.95, color[2]*0.95)), # Top
        ([0, 1, 5, 4], (color[0]*0.5, color[1]*0.5, color[2]*0.5))  # Bottom
    ]
    
    # Sort faces by average depth
    face_order = []
    for idx, (face_indices, f_col) in enumerate(faces):
        avg_z = np.mean(depths[face_indices])
        face_order.append((avg_z, face_indices, f_col))
    face_order.sort(key=lambda x: -x[0]) # draw farthest first
    
    for _, face_indices, f_col in face_order:
        pts = uv[face_indices]
        if np.all(pts > -5000):
            if fill_color is not None:
                cv2.fillPoly(img, [pts], [int(c) for c in f_col])
            cv2.polylines(img, [pts], True, (20, 20, 20), 1, cv2.LINE_AA)

print("3D geometry helper defined successfully.")
