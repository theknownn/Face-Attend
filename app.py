# from flask import Flask, request, jsonify
# from flask_cors import CORS
# import cv2
# import numpy as np
# import base64
# import mediapipe as mp
# from scipy.spatial import distance
# import time

# app = Flask(__name__)
# CORS(app)

# mp_face_mesh = mp.solutions.face_mesh

# face_mesh = mp_face_mesh.FaceMesh(
#     static_image_mode=False,
#     max_num_faces=1,
#     refine_landmarks=True
# )

# EAR_THRESHOLD = 0.27
# HEAD_THRESHOLD = 20
# BLINK_FRAMES = 3
# SESSION_TIMEOUT = 30

# LEFT_EYE = [33,160,158,133,153,144]
# RIGHT_EYE = [362,385,387,263,373,380]

# sessions = {}

# def calculate_EAR(eye):
#     A = distance.euclidean(eye[1], eye[5])
#     B = distance.euclidean(eye[2], eye[4])
#     C = distance.euclidean(eye[0], eye[3])
#     return (A+B)/(2.0*C)


# @app.route("/check_liveness", methods=["POST"])
# def check_liveness():
#     try:

#         data = request.json
#         image_data = data.get("image")
#         session_id = data.get("session_id", "default")

#         # Create session
#         if session_id not in sessions:
#             sessions[session_id] = {
#                 "head_left": False,
#                 "head_right": False,
#                 "blink": False,
#                 "blink_counter": 0,
#                 "start_time": time.time()
#             }

#         session = sessions[session_id]

#         # Timeout
#         if time.time() - session["start_time"] > SESSION_TIMEOUT:
#             sessions.pop(session_id)
#             return jsonify({"liveness": False, "step": "Session Expired. Restart"})

#         if not image_data:
#             return jsonify({"liveness": False, "step": "No Image Received"})

#         encoded = image_data.split(",")[1]
#         img_bytes = base64.b64decode(encoded)
#         np_arr = np.frombuffer(img_bytes, np.uint8)
#         frame = cv2.imdecode(np_arr, cv2.IMREAD_COLOR)

#         rgb = cv2.cvtColor(frame, cv2.COLOR_BGR2RGB)
#         results = face_mesh.process(rgb)

#         if not results.multi_face_landmarks:
#             return jsonify({"liveness": False, "step": "❌ No Face Detected"})

#         h, w, _ = frame.shape

#         for face_landmarks in results.multi_face_landmarks:

#             # 🔷 HEAD MOVEMENT
#             nose = face_landmarks.landmark[1]
#             nose_x = int(nose.x * w)

#             left = face_landmarks.landmark[234]
#             right = face_landmarks.landmark[454]

#             center = int((left.x*w + right.x*w)/2)

#             if nose_x < center - HEAD_THRESHOLD:
#                 session["head_left"] = True

#             if nose_x > center + HEAD_THRESHOLD:
#                 session["head_right"] = True

#             # 🔷 BLINK
#             left_eye = []
#             right_eye = []

#             for i in LEFT_EYE:
#                 x = int(face_landmarks.landmark[i].x * w)
#                 y = int(face_landmarks.landmark[i].y * h)
#                 left_eye.append((x, y))

#             for i in RIGHT_EYE:
#                 x = int(face_landmarks.landmark[i].x * w)
#                 y = int(face_landmarks.landmark[i].y * h)
#                 right_eye.append((x, y))

#             ear = (calculate_EAR(left_eye) + calculate_EAR(right_eye)) / 2.0

#             if ear < EAR_THRESHOLD:
#                 session["blink_counter"] += 1
#             else:
#                 if session["blink_counter"] >= BLINK_FRAMES:
#                     session["blink"] = True
#                 session["blink_counter"] = 0

#         # 🔷 STEP FLOW (MAIN PART)

#         # Step 1: Head Movement
#         if not (session["head_left"] and session["head_right"]):
#             return jsonify({
#                 "liveness": False,
#                 "step": "👉 Move Head Left & Right"
#             })

#         # Step 2: Blink
#         if (session["head_left"] and session["head_right"]) and not session["blink"]:
#             return jsonify({
#                 "liveness": False,
#                 "step": "👉 Head Movement Done ✅ Now Please Blink"
#             })

#         # Step 3: Success
#         if session["blink"]:
#             sessions.pop(session_id)

#             return jsonify({
#                 "liveness": True,
#                 "step": "✅ Liveness Verified Successfully"
#             })

#         return jsonify({"liveness": False})

#     except Exception as e:
#         print("ERROR:", e)
#         return jsonify({"liveness": False, "step": "❌ Server Error"})


# if __name__ == "__main__":
#     app.run(port=5000)







# liveness and face_recognition
# from flask import Flask, request, jsonify
# from flask_cors import CORS
# import cv2
# import numpy as np
# import base64
# import mediapipe as mp
# from scipy.spatial import distance
# import time
# import os
# import face_recognition

# app = Flask(__name__)
# CORS(app)

# # ==========================
# # CONFIGURATION
# # ==========================

# KNOWN_FACES_FOLDER = "face-attend-uploads"   # Folder where registered user images are stored
# EAR_THRESHOLD = 0.27
# HEAD_THRESHOLD = 20
# BLINK_FRAMES = 3
# SESSION_TIMEOUT = 30

# LEFT_EYE = [33,160,158,133,153,144]
# RIGHT_EYE = [362,385,387,263,373,380]

# sessions = {}

# # ==========================
# # MEDIAPIPE SETUP
# # ==========================

# mp_face_mesh = mp.solutions.face_mesh
# face_mesh = mp_face_mesh.FaceMesh(
#     static_image_mode=False,
#     max_num_faces=1,
#     refine_landmarks=True
# )

# # ==========================
# # LOAD REGISTERED FACES
# # ==========================

# known_encodings = []
# known_user_ids = []

# def load_known_faces():
#     print("Loading known faces...")
#     for file in os.listdir(KNOWN_FACES_FOLDER):
#         path = os.path.join(KNOWN_FACES_FOLDER, file)

#         image = face_recognition.load_image_file(path)
#         encodings = face_recognition.face_encodings(image)

#         if encodings:
#             known_encodings.append(encodings[0])

#             # Example filename: user_5.jpg → userId = 5
#             user_id = file.split("_")[1].split(".")[0]
#             known_user_ids.append(user_id)

#     print("Loaded", len(known_encodings), "faces")

# load_known_faces()

# # ==========================
# # EAR CALCULATION
# # ==========================

# def calculate_EAR(eye):
#     A = distance.euclidean(eye[1], eye[5])
#     B = distance.euclidean(eye[2], eye[4])
#     C = distance.euclidean(eye[0], eye[3])
#     return (A+B)/(2.0*C)

# # ==========================
# # API
# # ==========================

# @app.route("/check_liveness", methods=["POST"])
# def check_liveness():
#     try:
#         data = request.json
#         image_data = data.get("image")
#         session_id = data.get("session_id", "default")

#         if not image_data:
#             return jsonify({"success": False, "message": "No Image Received"})

#         # Create session
#         if session_id not in sessions:
#             sessions[session_id] = {
#                 "head_left": False,
#                 "head_right": False,
#                 "blink": False,
#                 "blink_counter": 0,
#                 "start_time": time.time()
#             }

#         session = sessions[session_id]

#         # Timeout
#         if time.time() - session["start_time"] > SESSION_TIMEOUT:
#             sessions.pop(session_id)
#             return jsonify({"success": False, "message": "Session Expired"})

#         # Decode Image
#         encoded = image_data.split(",")[1]
#         img_bytes = base64.b64decode(encoded)
#         np_arr = np.frombuffer(img_bytes, np.uint8)
#         frame = cv2.imdecode(np_arr, cv2.IMREAD_COLOR)

#         rgb = cv2.cvtColor(frame, cv2.COLOR_BGR2RGB)
#         results = face_mesh.process(rgb)

#         if not results.multi_face_landmarks:
#             return jsonify({"success": False, "message": "No Face Detected"})

#         h, w, _ = frame.shape

#         for face_landmarks in results.multi_face_landmarks:

#             # ======================
#             # HEAD MOVEMENT
#             # ======================
#             nose = face_landmarks.landmark[1]
#             nose_x = int(nose.x * w)

#             left = face_landmarks.landmark[234]
#             right = face_landmarks.landmark[454]

#             center = int((left.x*w + right.x*w)/2)

#             if nose_x < center - HEAD_THRESHOLD:
#                 session["head_left"] = True

#             if nose_x > center + HEAD_THRESHOLD:
#                 session["head_right"] = True

#             # ======================
#             # BLINK DETECTION
#             # ======================
#             left_eye = []
#             right_eye = []

#             for i in LEFT_EYE:
#                 x = int(face_landmarks.landmark[i].x * w)
#                 y = int(face_landmarks.landmark[i].y * h)
#                 left_eye.append((x, y))

#             for i in RIGHT_EYE:
#                 x = int(face_landmarks.landmark[i].x * w)
#                 y = int(face_landmarks.landmark[i].y * h)
#                 right_eye.append((x, y))

#             ear = (calculate_EAR(left_eye) + calculate_EAR(right_eye)) / 2.0

#             if ear < EAR_THRESHOLD:
#                 session["blink_counter"] += 1
#             else:
#                 if session["blink_counter"] >= BLINK_FRAMES:
#                     session["blink"] = True
#                 session["blink_counter"] = 0

#         # ======================
#         # STEP FLOW
#         # ======================

#         if not (session["head_left"] and session["head_right"]):
#             return jsonify({"success": False, "message": "Move Head Left & Right"})

#         if not session["blink"]:
#             return jsonify({"success": False, "message": "Now Blink"})

#         # ======================
#         # LIVENESS SUCCESS
#         # ======================

#         sessions.pop(session_id)

#         # ======================
#         # FACE RECOGNITION
#         # ======================

#         face_locations = face_recognition.face_locations(rgb)
#         face_encodings = face_recognition.face_encodings(rgb, face_locations)

#         if not face_encodings:
#             return jsonify({"success": False, "message": "Face Encoding Failed"})

#         captured_encoding = face_encodings[0]

#         matches = face_recognition.compare_faces(known_encodings, captured_encoding)
#         face_distances = face_recognition.face_distance(known_encodings, captured_encoding)

#         if True in matches:
#             best_match_index = np.argmin(face_distances)
#             user_id = known_user_ids[best_match_index]

#             return jsonify({
#                 "success": True,
#                 "message": "Face Matched",
#                 "user_id": user_id
#             })

#         return jsonify({"success": False, "message": "Face Not Matched"})

#     except Exception as e:
#         print("ERROR:", e)
#         return jsonify({"success": False, "message": "Server Error"})

# # ==========================
# # RUN
# # ==========================

# if __name__ == "__main__":
#     app.run(port=5000, debug=True)


from flask import Flask, request, jsonify
from flask_cors import CORS
import cv2
import numpy as np
import base64
import mediapipe as mp
from scipy.spatial import distance
import time
import os
import face_recognition

app = Flask(__name__)
CORS(app)

# ==========================
# CONFIGURATION
# ==========================

KNOWN_FACES_FOLDER = "face-attend-uploads"
EAR_THRESHOLD = 0.25
HEAD_THRESHOLD = 20
BLINK_FRAMES = 2
SESSION_TIMEOUT = 30

LEFT_EYE = [33,160,158,133,153,144]
RIGHT_EYE = [362,385,387,263,373,380]

sessions = {}

# ==========================
# MEDIAPIPE SETUP
# ==========================

mp_face_mesh = mp.solutions.face_mesh
face_mesh = mp_face_mesh.FaceMesh(
    static_image_mode=False,
    max_num_faces=1,
    refine_landmarks=True
)

# ==========================
# LOAD REGISTERED FACES
# ==========================

known_encodings = []
known_user_ids = []

def load_known_faces():
    print("Loading known faces...")
    for file in os.listdir(KNOWN_FACES_FOLDER):
        path = os.path.join(KNOWN_FACES_FOLDER, file)

        image = face_recognition.load_image_file(path)
        encodings = face_recognition.face_encodings(image)

        if encodings:
            known_encodings.append(encodings[0])
            user_id = file.split("_")[1].split(".")[0]
            known_user_ids.append(user_id)

    print("Loaded", len(known_encodings), "faces")

load_known_faces()

# ==========================
# EAR CALCULATION
# ==========================

def calculate_EAR(eye):
    A = distance.euclidean(eye[1], eye[5])
    B = distance.euclidean(eye[2], eye[4])
    C = distance.euclidean(eye[0], eye[3])
    return (A+B)/(2.0*C)

# ==========================
# API
# ==========================

@app.route("/check_liveness", methods=["POST"])
def check_liveness():
    try:
        data = request.json
        image_data = data.get("image")
        session_id = data.get("session_id", "default")

        if not image_data:
            return jsonify({
                "step": "No Image Received",
                "liveness": False
            })

        # Create new session if not exists
        if session_id not in sessions:
            sessions[session_id] = {
                "head_left": False,
                "head_right": False,
                "blink": False,
                "blink_counter": 0,
                "start_time": time.time()
            }

        session = sessions[session_id]

        # Session timeout
        if time.time() - session["start_time"] > SESSION_TIMEOUT:
            sessions.pop(session_id)
            return jsonify({
                "step": "Session Expired",
                "liveness": False
            })

        # Decode Image
        encoded = image_data.split(",")[1]
        img_bytes = base64.b64decode(encoded)
        np_arr = np.frombuffer(img_bytes, np.uint8)
        frame = cv2.imdecode(np_arr, cv2.IMREAD_COLOR)

        rgb = cv2.cvtColor(frame, cv2.COLOR_BGR2RGB)
        results = face_mesh.process(rgb)

        if not results.multi_face_landmarks:
            return jsonify({
                "step": "No Face Detected",
                "liveness": False
            })

        h, w, _ = frame.shape

        for face_landmarks in results.multi_face_landmarks:

            # ======================
            # HEAD MOVEMENT
            # ======================
            nose = face_landmarks.landmark[1]
            nose_x = int(nose.x * w)

            left = face_landmarks.landmark[234]
            right = face_landmarks.landmark[454]

            center = int((left.x*w + right.x*w)/2)

            if nose_x < center - HEAD_THRESHOLD:
                session["head_left"] = True

            if nose_x > center + HEAD_THRESHOLD:
                session["head_right"] = True

            # ======================
            # BLINK DETECTION
            # ======================
            left_eye = []
            right_eye = []

            for i in LEFT_EYE:
                x = int(face_landmarks.landmark[i].x * w)
                y = int(face_landmarks.landmark[i].y * h)
                left_eye.append((x, y))

            for i in RIGHT_EYE:
                x = int(face_landmarks.landmark[i].x * w)
                y = int(face_landmarks.landmark[i].y * h)
                right_eye.append((x, y))

            ear = (calculate_EAR(left_eye) + calculate_EAR(right_eye)) / 2.0

            if ear < EAR_THRESHOLD:
                session["blink_counter"] += 1
            else:
                if session["blink_counter"] >= BLINK_FRAMES:
                    session["blink"] = True
                session["blink_counter"] = 0

        # ======================
        # STEP FLOW
        # ======================

        if not (session["head_left"] and session["head_right"]):
            return jsonify({
                "step": "Move Head Left & Right",
                "liveness": False
            })

        if not session["blink"]:
            return jsonify({
                "step": "Now Blink",
                "liveness": False
            })

        # ======================
        # LIVENESS SUCCESS
        # ======================

        sessions.pop(session_id)

        # ======================
        # FACE RECOGNITION
        # ======================

        face_locations = face_recognition.face_locations(rgb)
        face_encodings = face_recognition.face_encodings(rgb, face_locations)

        if not face_encodings:
            return jsonify({
                "step": "Face Encoding Failed",
                "liveness": False
            })

        captured_encoding = face_encodings[0]

        matches = face_recognition.compare_faces(known_encodings, captured_encoding)
        face_distances = face_recognition.face_distance(known_encodings, captured_encoding)

        if True in matches:
            best_match_index = np.argmin(face_distances)
            user_id = int(known_user_ids[best_match_index])

            return jsonify({
                "step": "Face Verified Successfully",
                "liveness": True,
                "user_id": user_id
            })

        return jsonify({
            "step": "Face Not Matched",
            "liveness": False
        })

    except Exception as e:
        print("ERROR:", e)
        return jsonify({
            "step": "Server Error",
            "liveness": False
        })

# ==========================
# RUN
# ==========================

if __name__ == "__main__":
    app.run(port=5000, debug=True)