export interface ApiError {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  fieldErrors: Record<string, string> | null;
}

export function extractErrorMessage(err: any): string {
  const apiError = err?.error as ApiError | undefined;
  if (apiError?.fieldErrors && Object.keys(apiError.fieldErrors).length > 0) {
    return Object.values(apiError.fieldErrors).join('. ');
  }
  if (apiError?.message) {
    return apiError.message;
  }
  return 'Ocurrió un error al comunicarse con el servidor.';
}