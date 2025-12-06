export interface User {
  id?: number;
  username: string;
  email?: string;
  role: 'CLIENT' | 'VENDOR' | 'DELIVERER';
}
