import { User } from '@prisma/client';

export interface UserResponse {
  id: number;
  name: string;
  email: string;
}

export interface AuthResponse {
  accessToken: string;
  user: UserResponse;
}

// passwordHash tidak pernah dikirim ke aplikasi
export function toUserResponse(user: User): UserResponse {
  return { id: user.id, name: user.name, email: user.email };
}
