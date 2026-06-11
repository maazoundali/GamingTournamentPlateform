export interface AuthResponse {
  token: string;
  refreshToken: string;    // ← new
  type: string;
  userId: number;
  username: string;
  email: string;
  role: 'ADMIN' | 'PLAYER';
}

export interface LoginRequest {
  username: string;
  password: string;
}

export interface RegisterRequest {
  username: string;
  email: string;
  password: string;
  nickname: string;
  country?: string;
  gender?:  string;   // ← add
  age?:     number; 
}

export interface RefreshRequest {
  refreshToken: string;
}

export interface ChangePasswordRequest {
  currentPassword: string;
  newPassword:     string;
  confirmPassword: string;
}

export interface ChangeEmailRequest {
  currentPassword: string;
  newEmail:        string;
}

export interface ResetPasswordRequest {
  newPassword: string;
}