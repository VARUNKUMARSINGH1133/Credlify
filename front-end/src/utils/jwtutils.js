import { jwtDecode } from 'jwt-decode';

export function decodeUserFromToken(token) {
  try {
    const decoded = jwtDecode(token);
    return {
      email: decoded.sub,
      role: decoded.role,
      userId: decoded.userId,
    };
  } catch (e) {
    console.error("JWT decode error:", e);
    return null;
  }
}