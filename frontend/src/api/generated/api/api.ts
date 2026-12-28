export * from './auth.service';
import { AuthService } from './auth.service';
export * from './score.service';
import { ScoreService } from './score.service';
export * from './user.service';
import { UserService } from './user.service';
export const APIS = [AuthService, ScoreService, UserService];
