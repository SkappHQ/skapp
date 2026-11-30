import { useEffect, useState } from "react";

/** Counts down once a second from `seconds`; `restart` starts it again. */
const useCountdown = (seconds: number) => {
  const [remaining, setRemaining] = useState(seconds);

  useEffect(() => {
    if (remaining <= 0) return;

    const timer = window.setTimeout(
      () => setRemaining((value) => value - 1),
      1000
    );

    return () => window.clearTimeout(timer);
  }, [remaining]);

  return { remaining, restart: () => setRemaining(seconds) };
};

export default useCountdown;
