import { ConditionStatus, RentalStatus } from "../enums/model.enum";

export interface CreateRentalRequest {
  clientId: number;
  vehicleId: number;
  startDate: string;
  endDate: string;
}

export interface ReturnRentalRequest {
  returnDate: string;
  returnCondition: ConditionStatus;
}

export interface RentalResponse {
  id: number;
  clientId: number;
  clientName: string;
  vehicleId: number;
  vehiclePlate: string;
  vehicleInfo: string;
  employeeId: number;
  employeeName: string;
  startDate: string;
  endDate: string;
  returnDate: string | null;
  dailyRate: number;
  totalAmount: number;
  initialCondition: ConditionStatus;
  returnCondition: ConditionStatus | null;
  status: RentalStatus;
}