interface User {
  readonly id: number;
  name: string;
  roles?: Array<"admin" | "viewer">;
}

type Result<T> = { ok: true; value: T } | { ok: false; error: Error };

export class UserService<T extends User> {
  private cache = new Map<number, T>();

  constructor(private readonly baseUrl: string) {}

  @memoize
  async get(id: number): Promise<Result<T>> {
    const hit = this.cache.get(id);
    if (hit) return { ok: true, value: hit };
    const res = await fetch(`${this.baseUrl}/users/${id}`);
    return res.ok ? { ok: true, value: (await res.json()) as T } : { ok: false, error: new Error(res.statusText) };
  }
}

declare function memoize(target: unknown, key: string, d: PropertyDescriptor): void;
