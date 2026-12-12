function AlertSettings() {
  return (
    <div>
      <h1>Alert Settings</h1>

      <label>
        <input type="checkbox" defaultChecked />
        Enable Email Notifications
      </label>

      <br /><br />

      <label>
        <input type="checkbox" defaultChecked />
        Enable Telegram Notifications
      </label>

      <br /><br />

      <button>Save Settings</button>
    </div>
  );
}

export default AlertSettings;