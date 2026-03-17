import { Request, Response, NextFunction } from 'express';
import jwt from 'jsonwebtoken';
import { getJwtSecret } from '../db';

export interface AuthRequest extends Request {
  userId?: string;
}

/**
 * JWT verification middleware.
 * Reads the token from the `nfal_token` httpOnly cookie first,
 * then falls back to the Authorization Bearer header (for API clients).
 */
export function requireAuth(
  req: AuthRequest,
  res: Response,
  next: NextFunction,
): void {
  const cookieToken = (req.cookies as Record<string, string | undefined>)?.nfal_token;
  const headerToken = (req.headers.authorization ?? '').replace('Bearer ', '').trim();
  const token = cookieToken || headerToken || '';

  if (!token) {
    res.status(401).json({ error: 'Unauthorized' });
    return;
  }

  try {
    const secret = getJwtSecret();
    const payload = jwt.verify(token, secret) as { sub: string };
    req.userId = payload.sub;
    next();
  } catch {
    res.status(401).json({ error: 'Invalid or expired token' });
  }
}
