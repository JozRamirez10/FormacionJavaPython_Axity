import { ConditionStatus, VehicleStatus } from "../enums/model.enum";

export interface VehicleRequest {
  plateNumber: string;
  brand: string;
  model: string;
  modelYear: number;
  features: string;
  categoryId: number;
  dailyRate: number;
  status?: VehicleStatus;
  conditionStatus?: ConditionStatus;
}

export interface VehicleResponse {
  id: number;
  plateNumber: string;
  brand: string;
  model: string;
  modelYear: number;
  features: string;
  categoryId: number;
  categoryName: string;
  dailyRate: number;
  status: VehicleStatus;
  conditionStatus: ConditionStatus;
}