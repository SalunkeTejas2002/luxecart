export function PagePlaceholder({ title, description }) {
  return (
    <div className="page-container flex min-h-[50vh] flex-col items-center justify-center py-20 text-center">
      <h1 className="font-display text-3xl font-bold">{title}</h1>
      {description && <p className="mt-4 max-w-md text-luxe-muted">{description}</p>}
      <p className="mt-6 text-sm text-luxe-muted">Coming in the next development phase.</p>
    </div>
  );
}
