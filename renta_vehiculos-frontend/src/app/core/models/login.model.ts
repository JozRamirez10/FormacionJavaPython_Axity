export interface LoginRequest {
  employeeNumber: string;
  password: string;
}

export interface LoginResponse {
  token: string;
  employeeNumber: string;
  fullName: string;
  role: string;
}