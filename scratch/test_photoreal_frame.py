import cv2
import numpy as np
import os
import math

SCENARIOS_DIR = "app/src/main/assets/scenarios"
DEMO_DIR = "app/src/main/assets/demonstrations"
os.makedirs(DEMO_DIR, exist_ok=True)

def render_sample_scenario_1():
    bg_path = os.path.join(SCENARIOS_DIR, "scenario_01.jpg")
    bg = cv2.imread(bg_path)
    if bg is None:
        print("Error: Background image not found")
        return

    # Resize to 1280x720
    bg = cv2.resize(bg, (1280, 720))
    h, w, _ = bg.shape

    # Let's test rendering 1 frame of the car moving with photorealistic metallic shader
    frame = bg.copy()
    
    # Draw road shadow
    car_x, car_y = 640, 520
    car_w, car_h = 240, 110
    
    # Shadow
    shadow = np.zeros_like(frame)
    cv2.ellipse(shadow, (car_x, car_y + int(car_h*0.48)), (int(car_w*0.55), int(car_h*0.25)), 0, 0, 360, (20, 20, 20), -1)
    shadow = cv2.GaussianBlur(shadow, (31, 31), 10)
    frame = cv2.subtract(frame, shadow)
    
    # Metallic Car Body: Deep Midnight Navy with glossy specular gradient
    pts_lower = np.array([
        [car_x - int(car_w*0.48), car_y + int(car_h*0.35)],
        [car_x + int(car_w*0.48), car_y + int(car_h*0.35)],
        [car_x + int(car_w*0.44), car_y - int(car_h*0.05)],
        [car_x - int(car_w*0.44), car_y - int(car_h*0.05)]
    ], np.int32)
    cv2.fillPoly(frame, [pts_lower], (140, 45, 20)) # Rich metallic blue
    
    # Specular highlight on lower body
    cv2.line(frame, 
             (car_x - int(car_w*0.42), car_y - int(car_h*0.02)), 
             (car_x + int(car_w*0.42), car_y - int(car_h*0.02)), 
             (220, 120, 80), 2)

    # Cabin & Windshield
    pts_cabin = np.array([
        [car_x - int(car_w*0.38), car_y - int(car_h*0.05)],
        [car_x + int(car_w*0.38), car_y - int(car_h*0.05)],
        [car_x + int(car_w*0.28), car_y - int(car_h*0.45)],
        [car_x - int(car_w*0.28), car_y - int(car_h*0.45)]
    ], np.int32)
    cv2.fillPoly(frame, [pts_cabin], (35, 30, 25))
    
    # Windshield glass reflection (sky reflection gradient)
    pts_glass = np.array([
        [car_x - int(car_w*0.34), car_y - int(car_h*0.08)],
        [car_x + int(car_w*0.34), car_y - int(car_h*0.08)],
        [car_x + int(car_w*0.25), car_y - int(car_h*0.42)],
        [car_x - int(car_w*0.25), car_y - int(car_h*0.42)]
    ], np.int32)
    cv2.fillPoly(frame, [pts_glass], (120, 105, 90)) # Tinted glass reflection

    # Glowing LED Taillights (with Gaussian Bloom)
    for sign in [-1, 1]:
        tl_x = car_x + sign * int(car_w*0.38)
        tl_y = car_y + int(car_h*0.05)
        # Core LED
        cv2.rectangle(frame, (tl_x - 18, tl_y - 6), (tl_x + 18, tl_y + 6), (40, 40, 255), -1)
        # Bloom overlay
        bloom = np.zeros_like(frame)
        cv2.circle(bloom, (tl_x, tl_y), 32, (0, 0, 200), -1)
        bloom = cv2.GaussianBlur(bloom, (25, 25), 8)
        frame = cv2.addWeighted(frame, 1.0, bloom, 0.6, 0)

    # 4 Wheels with Rotating Alloy Spokes
    wheel_y = car_y + int(car_h*0.38)
    for sign in [-1, 1]:
        wx = car_x + sign * int(car_w*0.36)
        rw, rh = 22, 38
        # Rubber tire
        cv2.ellipse(frame, (wx, wheel_y), (rw, rh), 0, 0, 360, (25, 25, 25), -1)
        # Silver Alloy Rim
        cv2.ellipse(frame, (wx, wheel_y), (int(rw*0.7), int(rh*0.7)), 0, 0, 360, (180, 180, 180), -1)
        # Center Cap
        cv2.circle(frame, (wx, wheel_y), 4, (60, 60, 60), -1)
        # Rotating spokes
        angle = 0.5 # rot angle
        for sp in range(5):
            a = angle + sp * (2 * math.pi / 5)
            sx = int(wx + math.cos(a) * (rw*0.65))
            sy = int(wheel_y + math.sin(a) * (rh*0.65))
            cv2.line(frame, (wx, wheel_y), (sx, sy), (230, 230, 230), 2)

    out_test_path = "scratch/test_photoreal_frame.jpg"
    cv2.imwrite(out_test_path, frame)
    print("Sample photorealistic frame written to:", out_test_path)

if __name__ == "__main__":
    render_sample_scenario_1()
