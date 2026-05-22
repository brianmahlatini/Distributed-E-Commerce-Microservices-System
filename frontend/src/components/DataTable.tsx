interface DataTableProps<T extends Record<string, unknown>> {
  rows: T[];
  columns: Array<keyof T>;
}

export function DataTable<T extends Record<string, unknown>>({ rows, columns }: DataTableProps<T>) {
  return (
    <div className="table">
      {rows.map((row, index) => (
        <div className="table-row" key={String(row.id || row.orderId || index)}>
          {columns.map(column => <span key={String(column)}>{String(row[column] ?? '')}</span>)}
        </div>
      ))}
    </div>
  );
}

