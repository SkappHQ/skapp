import { useEffect, useState } from "react";

import { type UseIsTruncatedResult } from "~community/common/types/CommonTypes";

const useIsTruncated = (content: string): UseIsTruncatedResult => {
  const [element, setElement] = useState<Element | null>(null);
  const [isTruncated, setIsTruncated] = useState(false);

  useEffect(() => {
    const resizeObserver = new ResizeObserver((entries) => {
      const [entry] = entries;
      setIsTruncated(entry.target.scrollWidth > entry.target.clientWidth);
    });

    if (element) {
      resizeObserver.observe(element);
    }

    return () => resizeObserver.disconnect();
  }, [element, content]);

  return { isTruncated, setElement };
};

export default useIsTruncated;
