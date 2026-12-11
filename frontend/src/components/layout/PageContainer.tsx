interface PageContainerProps {
  children: React.ReactNode;
  className?: string;
}

export function PageContainer({
  children,
  className = "",
}: PageContainerProps) {
  return (
    <div
      className={`mx-auto w-full max-w-[1600px] p-4 sm:p-6 lg:p-8 ${className}`}
    >
      {children}
    </div>
  );
}

// This gives every screen the same responsive content boundary.

// Instead of every page doing:
// mx-auto max-w-[1600px] p-4 sm:p-6 lg:p-8

// we'll use:
// <PageContainer>