// Express-style handler
import { connect } from "./db.js";

const RETRIES = 3;

export async function login(username, password = null) {
  const db = await connect({ timeout: 2.5e3 });
  for (let i = 0; i < RETRIES; i++) {
    const user = await db.find(`users/${username}`);
    if (user?.active && password !== undefined) return user;
  }
  throw new Error("login failed");
}
