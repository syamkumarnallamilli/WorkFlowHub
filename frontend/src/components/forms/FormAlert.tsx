interface FormAlertProps {
  tone?: "error" | "success" | "info";
  children: React.ReactNode;
}

export function FormAlert({ tone = "error", children }: FormAlertProps) {
  const tones = {
    error: "border-[var(--danger)]/30 bg-[var(--danger)]/10 text-[var(--danger)]",
    success: "border-[var(--success)]/30 bg-[var(--success)]/10 text-[var(--success)]",
    info: "border-[var(--info)]/30 bg-[var(--info)]/10 text-[var(--info)]",
  };

  return (
    <div
      role={tone === "error" ? "alert" : "status"}
      className={`rounded-xl border px-3 py-2.5 text-sm ${tones[tone]}`}
    >
      {children}
    </div>
  );
}
