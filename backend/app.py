import csv
from pathlib import Path

# Project ke data folder ka path
PROJECT_FOLDER = Path(__file__).resolve().parent
BUS_FILE = PROJECT_FOLDER / "data" / "buses.csv"


def load_buses():
    with open(BUS_FILE, "r", newline="", encoding="utf-8") as file:
        reader = csv.DictReader(file)
        buses = list(reader)

    return buses


def main():
    buses = load_buses()

    print("\n===== College Bus Management System =====")
    print("Total buses:", len(buses))

    stop_name = input("\nEnter your bus stop: ").strip()

    if not stop_name:
        print("Please enter a valid bus stop.")
        return

    found = False

    for bus in buses:
        stops = bus["stops"].split(";")

        for stop in stops:
            if stop.strip().lower() == stop_name.lower():
                if not found:
                    print("\nBuses available at", stop_name, ":")
                    print("--------------------------------")

                print("Bus Number:", bus["bus_number"])
                print("Driver Name:", bus["driver_name"])
                print("Driver Phone:", bus["driver_phone"])
                print("Route:", bus["route"])
                print("Stops:", bus["stops"])
                print("--------------------------------")

                found = True
                break

    if not found:
        print("Sorry, no bus found for this stop.")


if __name__ == "__main__":
    main()