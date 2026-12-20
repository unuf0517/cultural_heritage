export type LoginArea = 'user' | 'admin'

export interface Account {
  id: string
  username: string
  nickname?: string | null
  email?: string | null
  accountType: 1 | 2 | 3
}

export interface LoginResult { token: string; expiresIn: number; user: Account }
export interface Captcha { captchaId: string; image: string }
export interface Menu { id: string; name: string; menuType: number; children: Menu[] }
interface Result<T> { code: number; msg: string | null; data: T }
interface Session { token: string; until: number }

export class ApiError extends Error {
  constructor(message: string, readonly status: number) {
    super(message)
  }
}

const apiBase = (process.env.VUE_APP_API_BASE || '/api/v1').replace(/\/$/, '')

async function request<T>(path: string, body?: object, token?: string, forcePost = false): Promise<T> {
  const headers: Record<string, string> = { Accept: 'application/json' }
  if (body) headers['Content-Type'] = 'application/json'
  if (token) headers.Authorization = 'Bearer ' + token
  let response: Response
  try {
    response = await fetch(apiBase + path, {
      method: body || forcePost ? 'POST' : 'GET',
      headers,
      body: body ? JSON.stringify(body) : undefined,
      cache: 'no-store'
    })
  } catch {
    throw new ApiError('暂时无法连接登录服务，请稍后重试。', 0)
  }
  let result: Result<T>
  try {
    result = await response.json()
  } catch {
    throw new ApiError('登录服务暂时不可用，请稍后重试。', response.status)
  }
  if (!response.ok || result.code !== 1) {
    throw new ApiError(result.msg || '请求未完成，请重试。', response.status)
  }
  return result.data
}

export const auth = {
  sendEmail: (email: string): Promise<null> => request('/auth/codes', { email, purpose: 'login' }),
  captcha: (): Promise<Captcha> => request('/auth/captcha'),
  userLogin: (email: string, code: string): Promise<LoginResult> => request('/auth/login', { email, code }),
  adminLogin: (username: string, password: string, captchaId: string, captchaCode: string): Promise<LoginResult> =>
    request('/admin/auth/login', { username, password, captchaId, captchaCode }),
  profile: (area: LoginArea, token: string): Promise<Account> =>
    request(area === 'admin' ? '/admin/profile' : '/app/profile', undefined, token),
  menus: (admin: boolean, token: string): Promise<Menu[]> =>
    request(admin ? '/admin/menus/me' : '/merchant/menus/me', undefined, token),
  logout: (token: string): Promise<null> => request('/auth/logout', undefined, token, true)
}

const sessionKey = (area: LoginArea): string => 'heritage:session:' + area

export function saveSession(area: LoginArea, result: LoginResult): void {
  const session: Session = { token: result.token, until: Date.now() + result.expiresIn * 1000 }
  sessionStorage.setItem(sessionKey(area), JSON.stringify(session))
}

export function loadSession(area: LoginArea): Session | null {
  const stored = sessionStorage.getItem(sessionKey(area))
  try {
    const parsed = stored ? JSON.parse(stored) as Session : null
    if (parsed && typeof parsed.token === 'string' && parsed.until > Date.now()) return parsed
  } catch {
    // 清理无法恢复的本地会话。
  }
  clearSession(area)
  return null
}

export function clearSession(area: LoginArea): void {
  sessionStorage.removeItem(sessionKey(area))
}
