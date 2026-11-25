import cv2
import numpy as np
import os
import math

SCENARIOS_DIR = "app/src/main/assets/scenarios"
bg_path = os.path.join(SCENARIOS_DIR, "scenario_01.jpg")
bg_img = cv2.imread(bg_path)
print("Scenario 01 background image loaded:", bg_img.shape if bg_img is not None else "None")

# Inspect dimensions
h, w, c = bg_img.shape
print(f"Base resolution: {w}x{h}")
