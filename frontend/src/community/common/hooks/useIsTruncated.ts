import { useEffect, useState } from "react";

interface UseIsTruncatedResult {
  isTruncated: boolean;
  setElement: (element: Element | null) => void;
}

const useIsTruncated = (content: string): UseIsTruncatedResult => {
  const [element, setElement] = useState<Element | null>(null);
  const [isTruncated, setIsTruncated] = useState<boolean>(false);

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
