interface NoticeProps {
  children?: string;
  slim?: boolean;
}

export function Notice({ children, slim }: NoticeProps) {
  if (!children) return null;
  return <div className={slim ? 'notice slim' : 'notice'}>{children}</div>;
}

