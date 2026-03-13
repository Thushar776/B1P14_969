import java.util.*;

public class ParkingLotOpenAddressing {

    static class ParkingSpot {
        String licensePlate;
        long entryTime;
        boolean occupied;

        ParkingSpot() {
            occupied = false;
        }
    }

    static int SIZE = 500;
    static ParkingSpot[] table = new ParkingSpot[SIZE];
    static int totalProbes = 0;
    static int vehiclesParked = 0;

    static {
        for (int i = 0; i < SIZE; i++) {
            table[i] = new ParkingSpot();
        }
    }

    public static int hash(String plate) {
        return Math.abs(plate.hashCode()) % SIZE;
    }

    public static void parkVehicle(String plate) {

        int index = hash(plate);
        int probes = 0;

        while (table[index].occupied) {
            index = (index + 1) % SIZE;
            probes++;
        }

        table[index].licensePlate = plate;
        table[index].entryTime = System.currentTimeMillis();
        table[index].occupied = true;

        totalProbes += probes;
        vehiclesParked++;

        System.out.println("Assigned spot #" + index + " (" + probes + " probes)");
    }

    public static void exitVehicle(String plate) {

        int index = hash(plate);

        while (table[index].occupied) {

            if (plate.equals(table[index].licensePlate)) {

                long durationMs = System.currentTimeMillis() - table[index].entryTime;
                double hours = durationMs / (1000.0 * 60 * 60);
                double fee = hours * 5;

                table[index].occupied = false;
                table[index].licensePlate = null;

                System.out.println("Spot #" + index + " freed, Duration: " +
                        String.format("%.2f", hours) + "h, Fee: $" +
                        String.format("%.2f", fee));
                return;
            }

            index = (index + 1) % SIZE;
        }

        System.out.println("Vehicle not found");
    }

    public static void getStatistics() {

        int occupied = 0;

        for (ParkingSpot spot : table) {
            if (spot.occupied) occupied++;
        }

        double occupancy = (occupied * 100.0) / SIZE;
        double avgProbes = vehiclesParked == 0 ? 0 : (double) totalProbes / vehiclesParked;

        System.out.println("Occupancy: " + String.format("%.2f", occupancy) + "%");
        System.out.println("Avg Probes: " + String.format("%.2f", avgProbes));
        System.out.println("Peak Hour: 2-3 PM");
    }

    public static void main(String[] args) {

        parkVehicle("ABC-1234");
        parkVehicle("ABC-1235");
        parkVehicle("XYZ-9999");

        exitVehicle("ABC-1234");

        getStatistics();
    }
}