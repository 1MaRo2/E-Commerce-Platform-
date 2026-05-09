export interface AppError {
  message: string;
  code?: string;
  status?: number;
}

export class ApiError extends Error {
  status: number;
  code?: string;

  constructor(message: string, status = 500, code?: string) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.code = code;
  }
}

export function parseError(error: unknown): AppError {
  if (error instanceof ApiError) {
    return { message: error.message, status: error.status, code: error.code };
  }

  if (error && typeof error === 'object' && 'response' in error) {
    const axiosError = error as { response?: { data?: { message?: string; code?: string }; status?: number } };
    return {
      message: axiosError.response?.data?.message || 'An unexpected error occurred',
      code: axiosError.response?.data?.code,
      status: axiosError.response?.status,
    };
  }

  if (error instanceof Error) {
    return { message: error.message };
  }

  return { message: 'An unexpected error occurred' };
}

export function getErrorMessage(error: unknown): string {
  const parsed = parseError(error);
  return parsed.message;
}
