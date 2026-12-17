import { RentalResponse } from "./rental.model";
import { VehicleResponse } from "./vehicle.model";

export interface RentalsReportResponse {
  totalRentals: number;
  totalRevenue: number;
  currency: string;
  rentals: RentalResponse[];
}

export interface ActiveRentalsReportResponse {
  activeCount: number;
  rentals: RentalResponse[];
}

export interface VehicleAvailabilityReportResponse {
  totalVehicles: number;
  availableCount: number;
  rentedCount: number;
  unavailableCount: number;
  vehicles: VehicleResponse[];
}