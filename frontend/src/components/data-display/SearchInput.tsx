"use client";

import {
  Search,
  X,
} from "lucide-react";
import { useEffect, useState } from "react";
import { useDebounce } from "@/hooks/useDebounce";

interface SearchInputProps {
  value?: string;
  placeholder?: string;
  debounceMs?: number;
  onChange: (value: string) => void;
  className?: string;
}

export function SearchInput({
  value = "",
  placeholder = "Search...",
  debounceMs = 400,
  onChange,
  className = "",
}: SearchInputProps) {
  const [inputValue, setInputValue] =
    useState(value);

  const debouncedValue =
    useDebounce(
      inputValue,
      debounceMs,
    );

  useEffect(() => {
    onChange(debouncedValue);
  }, [
    debouncedValue,
    onChange,
  ]);

  useEffect(() => {
    setInputValue(value);
  }, [value]);

  return (
    <div
      className={`relative min-w-0 flex-1 sm:max-w-md ${className}`}
    >
      <Search
        size={15}
        className="pointer-events-none absolute left-3 top-1/2 -translate-y-1/2 text-[var(--muted-foreground)]"
      />

      <input
        value={inputValue}
        onChange={(event) =>
          setInputValue(
            event.target.value,
          )
        }
        placeholder={placeholder}
        className="h-10 w-full rounded-xl border border-white/[0.07] bg-white/[0.025] pl-9 pr-9 text-sm text-white outline-none placeholder:text-[var(--muted-foreground)] transition-colors focus:border-[var(--primary)]/40 focus:bg-white/[0.04]"
      />

      {inputValue && (
        <button
          type="button"
          onClick={() =>
            setInputValue("")
          }
          className="absolute right-2.5 top-1/2 flex h-6 w-6 -translate-y-1/2 items-center justify-center rounded-md text-[var(--muted-foreground)] hover:bg-white/[0.06] hover:text-white"
          aria-label="Clear search"
        >
          <X size={13} />
        </button>
      )}
    </div>
  );
}