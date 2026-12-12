export interface ApiResponse<T> {
  success: boolean
  message: string
  data: T
  timestamp: string
  correlationId?: string
}

export interface ApiErrorBody {
  success: false
  message: string
  errorCode?: string
  fieldErrors?: Record<string, string>
  timestamp: string
  correlationId?: string
}

export interface PlatformHealth {
  status: string
  service: string
  version: string
  environment: string
  mongodb: string
  redis: string
  timezone: string
}
