"use client";

import { useState } from "react";

interface TooltipProps {
  content: string;
  children: React.ReactNode;
}

export function Tooltip({
  content,
  children,
}: TooltipProps) {
  const [visible, setVisible] =
    useState(false);

  return (
    <div
      className="relative inline-flex"
      onMouseEnter={() => setVisible(true)}
      onMouseLeave={() => setVisible(false)}
    >
      {children}

      {visible && (
        <div className="pointer-events-none absolute bottom-[calc(100%+8px)] left-1/2 z-50 -translate-x-1/2 whitespace-nowrap rounded-lg border border-white/[0.08] bg-[#151920] px-2.5 py-1.5 text-[10px] text-white shadow-xl">
          {content}
        </div>
      )}
    </div>
  );
}