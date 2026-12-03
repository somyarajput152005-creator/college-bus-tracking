from flask import Flask, request, jsonify , render_template

app = Flask(__name__)

@app.route("/map")
def show_map():
    return render_template("map.html")

@app.route("/sender")
def show_sender():
    return render_template("sender.html")

# Temporary storage for bus locations
bus_locations = {}


@app.route("/")
def home():
    return "College Bus Tracking API is running!"


@app.route("/api/location/<bus_id>", methods=["GET"])
def get_location(bus_id):
    location = bus_locations.get(bus_id)

    if location is None:
        return jsonify({
            "message": "Location not available yet"
        }), 404

    return jsonify(location)


@app.route("/api/location", methods=["POST"])
def update_location():
    data = request.get_json(silent=True)

    if not isinstance(data, dict):
        return jsonify({"error": "JSON data required"}), 400

    bus_id = data.get("bus_id")
    latitude = data.get("latitude")
    longitude = data.get("longitude")

    if not bus_id or latitude is None or longitude is None:
        return jsonify({
            "error": "bus_id, latitude and longitude are required"
        }), 400

    try:
        latitude = float(latitude)
        longitude = float(longitude)
    except (TypeError, ValueError):
        return jsonify({"error": "Coordinates must be numbers"}), 400

    if not (-90 <= latitude <= 90 and -180 <= longitude <= 180):
        return jsonify({"error": "Invalid coordinates"}), 400

    bus_locations[bus_id] = {
        "bus_id": bus_id,
        "latitude": latitude,
        "longitude": longitude
    }

    return jsonify({
        "message": "Location updated successfully",
        "location": bus_locations[bus_id]
    })

import os 

if __name__ == "__main__":
    app.run(host="0.0.0.0", port=int(os.environ.get("PORT",5000)))