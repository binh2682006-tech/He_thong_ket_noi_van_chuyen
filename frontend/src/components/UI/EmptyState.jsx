// Trạng thái trống: icon + mô tả + nút hành động tiếp theo.
export default function EmptyState({ icon = null, title, description, action = null, className = '' }) {
  return (
    <div className={`text-center py-10 px-4 ${className}`}>
      {icon && <div className="text-3xl mb-2 text-slate-400">{icon}</div>}
      {title && <p className="font-semibold text-slate-700">{title}</p>}
      {description && <p className="text-sm text-slate-500 mt-1">{description}</p>}
      {action && <div className="mt-4 flex justify-center">{action}</div>}
    </div>
  );
}
