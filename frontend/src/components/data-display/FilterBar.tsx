"use client";

import {
  Search,
  SlidersHorizontal,
  X,
} from "lucide-react";
import { SearchInput } from "@/components/data-display/SearchInput";
export interface FilterOption {
  label: string;
  value: string;
}

export interface SelectFilterConfig {
  id: string;
  label?: string;
  placeholder?: string;
  options: FilterOption[];
}

export interface FilterBarValues {
  search?: string;
  [key: string]: string | undefined;
}

interface FilterBarProps {
  values: FilterBarValues;

  searchPlaceholder?: string;

  selectFilters?: SelectFilterConfig[];

  onSearchChange?: (
    value: string,
  ) => void;

  onFilterChange: (
    filterId: string,
    value: string,
  ) => void;

  onClear: () => void;
}

export function FilterBar({
  values,
  searchPlaceholder = "Search...",
  selectFilters = [],
  onSearchChange,
  onFilterChange,
  onClear,
}: FilterBarProps) {
  const hasFilters =
    Object.entries(values).some(
      ([key, value]) =>
        key === "search"
          ? Boolean(value)
          : Boolean(value && value !== "ALL"),
    );

  return (
    <div className="flex flex-col gap-3 lg:flex-row lg:items-center lg:justify-between">
      <div className="flex min-w-0 flex-1 flex-col gap-2 sm:flex-row sm:flex-wrap">
        {onSearchChange && (
  <SearchInput
    value={values.search ?? ""}
    placeholder={searchPlaceholder}
    onChange={onSearchChange}
  />
)}
        

        {selectFilters.map(
          (filter) => (
            <div
              key={filter.id}
              className="relative"
            >
              <SlidersHorizontal
                size={14}
                className="pointer-events-none absolute left-3 top-1/2 -translate-y-1/2 text-[var(--muted-foreground)]"
              />

              <select
                value={
                  values[filter.id] ??
                  "ALL"
                }
                onChange={(event) =>
                  onFilterChange(
                    filter.id,
                    event.target.value,
                  )
                }
                aria-label={
                  filter.label ??
                  filter.placeholder ??
                  filter.id
                }
                className="h-10 w-full appearance-none rounded-xl border border-white/[0.07] bg-white/[0.025] pl-9 pr-8 text-xs text-white outline-none focus:border-[var(--primary)]/40 sm:w-40"
              >
                {filter.placeholder && (
                  <option
                    value="ALL"
                    className="bg-[#111419]"
                  >
                    {filter.placeholder}
                  </option>
                )}

                {filter.options.map(
                  (option) => (
                    <option
                      key={option.value}
                      value={option.value}
                      className="bg-[#111419]"
                    >
                      {option.label}
                    </option>
                  ),
                )}
              </select>
            </div>
          ),
        )}
      </div>

      {hasFilters && (
        <button
          type="button"
          onClick={onClear}
          className="flex h-9 shrink-0 items-center justify-center gap-1.5 rounded-lg px-3 text-xs text-[var(--muted)] transition-colors hover:bg-white/[0.05] hover:text-white"
        >
          <X size={13} />

          Clear filters
        </button>
      )}
    </div>
  );
}