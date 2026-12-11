"use client";

import { useState } from "react";

export interface TabItem {
  id: string;
  label: string;
  count?: number;
  disabled?: boolean;
}

interface TabsProps {
  items: TabItem[];
  value?: string;
  defaultValue?: string;
  onChange?: (value: string) => void;
}

export function Tabs({
  items,
  value,
  defaultValue,
  onChange,
}: TabsProps) {
  const [internalValue, setInternalValue] =
    useState(
      defaultValue ?? items[0]?.id,
    );

  const activeValue = value ?? internalValue;

  const handleChange = (nextValue: string) => {
    if (value === undefined) {
      setInternalValue(nextValue);
    }

    onChange?.(nextValue);
  };

  return (
    <div className="flex max-w-full overflow-x-auto border-b border-white/[0.06]">
      <div className="flex min-w-max items-center gap-1">
        {items.map((item) => {
          const active =
            item.id === activeValue;

          return (
            <button
              key={item.id}
              disabled={item.disabled}
              onClick={() =>
                handleChange(item.id)
              }
              className={`
                relative flex h-10 items-center gap-2
                px-3 text-xs font-medium
                transition-colors
                disabled:pointer-events-none
                disabled:opacity-40
                ${
                  active
                    ? "text-white"
                    : "text-[var(--muted)] hover:text-white"
                }
              `}
            >
              {item.label}

              {item.count !== undefined && (
                <span
                  className={`
                    rounded-md px-1.5 py-0.5 text-[9px]
                    ${
                      active
                        ? "bg-white/[0.08] text-white"
                        : "bg-white/[0.04] text-[var(--muted-foreground)]"
                    }
                  `}
                >
                  {item.count}
                </span>
              )}

              {active && (
                <span className="absolute inset-x-2 bottom-0 h-px bg-[var(--primary)]" />
              )}
            </button>
          );
        })}
      </div>
    </div>
  );
}