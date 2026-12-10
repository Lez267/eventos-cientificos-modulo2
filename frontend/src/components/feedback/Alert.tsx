import React from 'react';
import { AlertCircle, AlertTriangle, CheckCircle2, Info } from 'lucide-react';

interface AlertProps {
  variant?: 'info' | 'success' | 'warning' | 'danger';
  title?: string;
  children: React.ReactNode;
}

export function Alert({ variant = 'info', title, children }: AlertProps) {
  const icons = {
    info: <Info size={20} aria-hidden="true" style={{ flexShrink: 0, marginTop: 2 }} />,
    success: <CheckCircle2 size={20} aria-hidden="true" style={{ flexShrink: 0, marginTop: 2 }} />,
    warning: <AlertTriangle size={20} aria-hidden="true" style={{ flexShrink: 0, marginTop: 2 }} />,
    danger: <AlertCircle size={20} aria-hidden="true" style={{ flexShrink: 0, marginTop: 2 }} />,
  };

  return (
    <div
      className={`alert alert-${variant}`}
      role={variant === 'danger' || variant === 'warning' ? 'alert' : 'status'}
      aria-live={variant === 'danger' ? 'assertive' : 'polite'}
    >
      {icons[variant]}
      <div style={{ flex: 1 }}>
        {title && <div style={{ fontWeight: 600, marginBottom: 4 }}>{title}</div>}
        <div>{children}</div>
      </div>
    </div>
  );
}
