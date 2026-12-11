"use client";

import {
  ArrowDown,
  ArrowUp,
  ArrowUpDown,
  MoreHorizontal,
} from "lucide-react";
import {
  useMemo,
  useState,
} from "react";

export interface ColumnDef<T> {
  id: string;
  header: React.ReactNode;

  accessorKey?: keyof T;

  accessor?: (row: T) => unknown;

  sortable?: boolean;

  cell?: (
    row: T,
  ) => React.ReactNode;

  className?: string;
}

export interface RowAction<T> {
  id: string;
  label: string;

  icon?: React.ComponentType<{
    size?: number;
    className?: string;
  }>;

  onClick: (row: T) => void;

  visible?: (row: T) => boolean;

  disabled?: (row: T) => boolean;

  destructive?: boolean;
}

interface DataTableProps<T> {
  data: T[];

  columns: ColumnDef<T>[];

  actions?: RowAction<T>[];

  getRowId: (row: T) => string;

  loading?: boolean;

  error?: boolean;

  emptyState?: React.ReactNode;

  errorState?: React.ReactNode;

  selectable?: boolean;

  onSelectionChange?: (
    rows: T[],
  ) => void;
}
type SortDirection =
  | "asc"
  | "desc";

interface SortState {
  columnId: string;
  direction: SortDirection;
}

export function DataTable<T>({
  data,
  columns,
  actions = [],
  getRowId,
  loading = false,
  error = false,
  emptyState,
  errorState,
  selectable = false,
  onSelectionChange,
}: DataTableProps<T>) {
  const [sort, setSort] =
    useState<SortState | null>(null);

  const [selectedIds, setSelectedIds] =
    useState<Set<string>>(
      new Set(),
    );

  const sortedData = useMemo(() => {
    if (!sort) {
      return data;
    }

    const column = columns.find(
      (item) =>
        item.id === sort.columnId,
    );

    if (!column) {
      return data;
    }

    const getValue = (row: T) => {
      if (column.accessor) {
        return column.accessor(row);
      }

      if (column.accessorKey) {
        return row[column.accessorKey];
      }

      return undefined;
    };

    return [...data].sort(
      (a, b) => {
        const first = getValue(a);
        const second = getValue(b);

        if (
          first === undefined ||
          first === null
        ) {
          return 1;
        }

        if (
          second === undefined ||
          second === null
        ) {
          return -1;
        }

        let comparison = 0;

        if (
          typeof first === "number" &&
          typeof second === "number"
        ) {
          comparison =
            first - second;
        } else {
          comparison = String(first).localeCompare(
            String(second),
            undefined,
            {
              numeric: true,
              sensitivity: "base",
            },
          );
        }

        return sort.direction === "asc"
          ? comparison
          : -comparison;
      },
    );
  }, [data, columns, sort]);

  const visibleActions = (
    row: T,
  ) =>
    actions.filter(
      (action) =>
        action.visible?.(row) ??
        true,
    );

  const toggleSort = (
    column: ColumnDef<T>,
  ) => {
    if (!column.sortable) {
      return;
    }

    setSort((current) => {
      if (
        !current ||
        current.columnId !== column.id
      ) {
        return {
          columnId: column.id,
          direction: "asc",
        };
      }

      if (current.direction === "asc") {
        return {
          columnId: column.id,
          direction: "desc",
        };
      }

      return null;
    });
  };

  const toggleRow = (row: T) => {
    const id = getRowId(row);

    const next = new Set(
      selectedIds,
    );

    if (next.has(id)) {
      next.delete(id);
    } else {
      next.add(id);
    }

    setSelectedIds(next);

    onSelectionChange?.(
      data.filter((item) =>
        next.has(getRowId(item)),
      ),
    );
  };

  const toggleAll = () => {
    if (
      selectedIds.size ===
      data.length
    ) {
      const next = new Set<string>();

      setSelectedIds(next);
      onSelectionChange?.([]);
      return;
    }

    const next = new Set(
      data.map(getRowId),
    );

    setSelectedIds(next);
    onSelectionChange?.(data);
  };

  const allSelected =
    data.length > 0 &&
    selectedIds.size === data.length;

  const someSelected =
    selectedIds.size > 0 &&
    !allSelected;

  if (error) {
    return (
      <div className="overflow-hidden rounded-2xl border border-white/[0.08] bg-[var(--surface)]">
        {errorState}
      </div>
    );
  }

  if (loading) {
    return (
      <div className="overflow-hidden rounded-2xl border border-white/[0.08] bg-[var(--surface)]">
        <div className="space-y-4 p-6">
          {Array.from({
            length: 6,
          }).map((_, index) => (
            <div
              key={index}
              className="h-10 animate-pulse rounded-lg bg-white/[0.05]"
            />
          ))}
        </div>
      </div>
    );
  }

  if (data.length === 0) {
    return (
      <div className="overflow-hidden rounded-2xl border border-white/[0.08] bg-[var(--surface)]">
        {emptyState}
      </div>
    );
  }

  return (
    <div className="overflow-hidden rounded-2xl border border-white/[0.08] bg-[var(--surface)]">
      <div className="w-full overflow-x-auto">
        <table className="w-full min-w-[720px] border-collapse">
          <thead>
            <tr className="border-b border-white/[0.06] bg-white/[0.015]">
              {selectable && (
                <th className="w-12 px-4 py-3 text-left">
                  <input
                    type="checkbox"
                    checked={allSelected}
                    ref={(element) => {
                      if (element) {
                        element.indeterminate =
                          someSelected;
                      }
                    }}
                    onChange={toggleAll}
                    className="accent-[var(--primary)]"
                    aria-label="Select all rows"
                  />
                </th>
              )}

              {columns.map(
                (column) => {
                  const active =
                    sort?.columnId ===
                    column.id;

                  return (
                    <th
                      key={column.id}
                      className={`px-4 py-3 text-left text-[10px] font-semibold uppercase tracking-[0.12em] text-[var(--muted-foreground)] ${column.className ?? ""}`}
                    >
                      {column.sortable ? (
                        <button
                          onClick={() =>
                            toggleSort(column)
                          }
                          className="group inline-flex items-center gap-1.5 hover:text-white"
                        >
                          {column.header}

                          {!active && (
                            <ArrowUpDown
                              size={12}
                              className="opacity-40"
                            />
                          )}

                          {active &&
                            sort.direction ===
                              "asc" && (
                              <ArrowUp
                                size={12}
                                className="text-[var(--primary)]"
                              />
                            )}

                          {active &&
                            sort.direction ===
                              "desc" && (
                              <ArrowDown
                                size={12}
                                className="text-[var(--primary)]"
                              />
                            )}
                        </button>
                      ) : (
                        column.header
                      )}
                    </th>
                  );
                },
              )}

              {actions.length > 0 && (
                <th className="w-12 px-4 py-3" />
              )}
            </tr>
          </thead>

          <tbody>
            {sortedData.map(
              (row) => {
                const rowId =
                  getRowId(row);

                const rowActions =
                  visibleActions(row);

                return (
                  <tr
                    key={rowId}
                    className="group border-b border-white/[0.04] transition-colors last:border-0 hover:bg-white/[0.025]"
                  >
                    {selectable && (
                      <td className="px-4 py-4">
                        <input
                          type="checkbox"
                          checked={selectedIds.has(
                            rowId,
                          )}
                          onChange={() =>
                            toggleRow(row)
                          }
                          className="accent-[var(--primary)]"
                          aria-label="Select row"
                        />
                      </td>
                    )}

                    {columns.map(
                      (column) => (
                        <td
                          key={column.id}
                          className={`px-4 py-4 text-sm ${column.className ?? ""}`}
                        >
                          {column.cell
                            ? column.cell(row)
                            : column.accessorKey
                              ? String(
                                  row[
                                    column
                                      .accessorKey
                                  ] ?? "—",
                                )
                              : column.accessor
                                ? String(
                                    column.accessor(
                                      row,
                                    ) ??
                                      "—",
                                  )
                                : "—"}
                        </td>
                      ),
                    )}

                    {actions.length > 0 && (
                      <td className="px-4 py-4 text-right">
                        {rowActions.length >
                          0 && (
                          <RowActionMenu
                            row={row}
                            actions={
                              rowActions
                            }
                          />
                        )}
                      </td>
                    )}
                  </tr>
                );
              },
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}
interface RowActionMenuProps<T> {
  row: T;
  actions: RowAction<T>[];
}

function RowActionMenu<T>({
  row,
  actions,
}: RowActionMenuProps<T>) {
  const [open, setOpen] =
    useState(false);

  return (
    <div className="relative inline-block">
      <button
        onClick={() =>
          setOpen((value) => !value)
        }
        className="flex h-8 w-8 items-center justify-center rounded-lg text-[var(--muted)] opacity-0 transition-all hover:bg-white/[0.06] hover:text-white group-hover:opacity-100"
        aria-label="Row actions"
      >
        <MoreHorizontal size={16} />
      </button>

      {open && (
        <>
          <button
            className="fixed inset-0 z-40 cursor-default"
            onClick={() => setOpen(false)}
            aria-label="Close actions"
          />

          <div className="absolute right-0 top-[calc(100%+4px)] z-50 min-w-44 rounded-xl border border-white/[0.08] bg-[#111419] p-1.5 shadow-2xl">
            {actions.map(
              (action) => {
                const Icon =
                  action.icon;

                const disabled =
                  action.disabled?.(
                    row,
                  ) ?? false;

                return (
                  <button
                    key={action.id}
                    disabled={disabled}
                    onClick={() => {
                      setOpen(false);
                      action.onClick(row);
                    }}
                    className={`
                      flex w-full items-center gap-2
                      rounded-lg px-3 py-2
                      text-left text-xs
                      transition-colors
                      disabled:pointer-events-none
                      disabled:opacity-40
                      ${
                        action.destructive
                          ? "text-rose-300 hover:bg-rose-400/10"
                          : "text-[var(--muted)] hover:bg-white/[0.05] hover:text-white"
                      }
                    `}
                  >
                    {Icon && (
                      <Icon size={14} />
                    )}

                    {action.label}
                  </button>
                );
              },
            )}
          </div>
        </>
      )}
    </div>
  );
}