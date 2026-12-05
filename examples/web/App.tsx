import { useState } from "react";

export function App({ title }: { title: string }) {
  const [count, setCount] = useState<number>(0);
  return (
    <button className="primary" onClick={() => setCount(count + 1)}>
      {title}: {count}
    </button>
  );
}
