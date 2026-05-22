interface BrandProps {
  compact?: boolean;
  subtitle?: string;
}

export function Brand({ compact, subtitle }: BrandProps) {
  return (
    <div className={compact ? 'brand compact' : 'brand'}>
      <div className="brand-mark">EC</div>
      <div>
        <strong>Commerce Hub</strong>
        {subtitle && <span>{subtitle}</span>}
      </div>
    </div>
  );
}

