"use client";

import {
  useEffect,
  useRef,
  useState,
} from "react";

interface DropdownProps {
  trigger: React.ReactNode;
  children: React.ReactNode;
  align?: "left" | "right";
}

export function Dropdown({
  trigger,
  children,
  align = "right",
}: DropdownProps) {
  const [open, setOpen] = useState(false);
  const ref = useRef<HTMLDivElement>(null);

  useEffect(() => {
    const handleClickOutside = (
      event: MouseEvent,
    ) => {
      if (
        ref.current &&
        !ref.current.contains(
          event.target as Node,
        )
      ) {
        setOpen(false);
      }
    };

    document.addEventListener(
      "mousedown",
      handleClickOutside,
    );

    return () =>
      document.removeEventListener(
        "mousedown",
        handleClickOutside,
      );
  }, []);

  return (
    <div
      ref={ref}
      className="relative"
    >
      <div
        onClick={() =>
          setOpen((value) => !value)
        }
      >
        {trigger}
      </div>

      {open && (
        <div
          className={`
            absolute top-[calc(100%+8px)] z-50
            min-w-48 overflow-hidden
            rounded-xl border border-white/[0.08]
            bg-[#111419] p-1.5 shadow-2xl
            ${
              align === "right"
                ? "right-0"
                : "left-0"
            }
          `}
        >
          {children}
        </div>
      )}
    </div>
  );
}