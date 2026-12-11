import { Surface } from "@/components/ui/Surface";

interface AuthCardProps {
  title: string;
  description?: string;
  children: React.ReactNode;
  footer?: React.ReactNode;
  wide?: boolean;
}

export function AuthCard({
  title,
  description,
  children,
  footer,
  wide = false,
}: AuthCardProps) {
  return (
    <div className="flex min-h-screen items-center justify-center px-4 py-10">
      <div className={`w-full ${wide ? "max-w-2xl" : "max-w-md"}`}>
        <div className="mb-6 text-center">
          <p className="text-sm font-semibold tracking-wide text-[var(--primary)]">
            WorkFlowHub
          </p>
          <h1 className="mt-3 text-2xl font-semibold">{title}</h1>
          {description && (
            <p className="mt-2 text-sm text-[var(--muted)]">{description}</p>
          )}
        </div>

        <Surface glow className="p-6 sm:p-8">
          {children}
        </Surface>

        {footer && (
          <div className="mt-5 text-center text-sm text-[var(--muted)]">
            {footer}
          </div>
        )}
      </div>
    </div>
  );
}
