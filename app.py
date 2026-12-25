from flask import Flask, render_template, request, jsonify
import joblib
import numpy as np

app = Flask(__name__)

# Load trained Machine Learning model
model = joblib.load("model/crop_model.pkl")


# Home page
@app.route("/")
def home():
    return render_template("index.html")


# Website prediction
@app.route("/predict", methods=["POST"])
def predict():

    try:
        N = float(request.form["N"])
        P = float(request.form["P"])
        K = float(request.form["K"])
        temperature = float(request.form["temperature"])
        humidity = float(request.form["humidity"])
        ph = float(request.form["ph"])
        rainfall = float(request.form["rainfall"])

        input_data = np.array([[
            N, P, K, temperature, humidity, ph, rainfall
        ]])

        prediction = model.predict(input_data)

        return render_template(
            "index.html",
            result=str(prediction[0])
        )

    except Exception as e:
        return render_template(
            "index.html",
            result="Error: " + str(e)
        )


# Android App API
@app.route("/api/predict", methods=["POST"])
def api_predict():

    try:
        data = request.get_json()

        input_data = np.array([[
            float(data["N"]),
            float(data["P"]),
            float(data["K"]),
            float(data["temperature"]),
            float(data["humidity"]),
            float(data["ph"]),
            float(data["rainfall"])
        ]])

        prediction = model.predict(input_data)

        return jsonify({
            "recommended_crop": str(prediction[0])
        })

    except Exception as e:
        return jsonify({
            "error": str(e)
        }), 400


# Run Flask server
if __name__ == "__main__":
   app.run(host="0.0.0.0", port=5000, debug=True)