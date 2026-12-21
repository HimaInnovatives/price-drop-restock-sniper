function AlertHistory() {
  return (
    <div>
      <h1>Alert History</h1>

      <p>
        View your previous price drop and restock notifications.
      </p>

      <p style={{ color: "orange" }}>
        Note: Alert History is currently a frontend placeholder.
        Backend API integration is pending.
      </p>

      <table border="1" cellPadding="10" cellSpacing="0">
        <thead>
          <tr>
            <th>Product Name</th>
            <th>Alert Type</th>
            <th>Previous Price</th>
            <th>Current Price</th>
            <th>Date</th>
            <th>Status</th>
          </tr>
        </thead>

        <tbody>
          <tr>
            <td colSpan="6" align="center">
              No notification history available yet.
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  );
}

export default AlertHistory;