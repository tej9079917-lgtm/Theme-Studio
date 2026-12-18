using System.Diagnostics;
using System.Drawing.Drawing2D;
using System.IO.Compression;
using System.Media;
using System.Text;
using System.Text.Json;
using Microsoft.Win32;

namespace UniversalThemeStudio.Windows;

internal sealed class LoadedThemeItem
{
    public string Name { get; set; } = "Untitled Theme";
    public string Creator { get; set; } = "Universal Theme Studio";
    public string Description { get; set; } = string.Empty;
    public string Category { get; set; } = "CUSTOM";
    public string PrimaryHex { get; set; } = "#3B82F6";
    public string SecondaryHex { get; set; } = "#7C5CFF";
    public string TertiaryHex { get; set; } = "#06D6A0";
    public string IconShape { get; set; } = "SQUIRCLE";
    public string SoundProfile { get; set; } = "Crystal Chime";
    public double GlassBlurIntensity { get; set; } = 0.55;
    public double GlassOpacity { get; set; } = 0.72;
    public byte[]? ThumbnailPngBytes { get; set; }
    public string? RawWindowsThemeIni { get; set; }

    public override string ToString() => $"{Name}  ({PrimaryHex})";
}

internal sealed class LoadedSoundItem
{
    public string PackName { get; set; } = "Custom Sound Pack";
    public string SlotLabel { get; set; } = "Notification";
    public string FileName { get; set; } = "notification.wav";
    public byte[] AudioBytes { get; set; } = Array.Empty<byte>();

    public override string ToString() => $"{PackName} — {SlotLabel} ({FileName})";
}

public sealed class MainForm : Form
{
    private readonly List<LoadedThemeItem> _themes = new();
    private readonly List<LoadedSoundItem> _sounds = new();

    private readonly ListBox _themeListBox;
    private readonly ListBox _soundListBox;
    private readonly PictureBox _previewBox;
    private readonly Label _titleLabel;
    private readonly Label _metaLabel;
    private readonly Label _glassLabel;
    private readonly Label _statusLabel;
    private readonly Panel _swatch1;
    private readonly Panel _swatch2;
    private readonly Panel _swatch3;
    private readonly CheckBox _darkModeCheck;
    private readonly CheckBox _transparencyCheck;
    private readonly CheckBox _extractSoundsCheck;
    private readonly Button _applyButton;
    private readonly Button _playSoundButton;
    private readonly Button _openSoundsFolderButton;

    private SoundPlayer? _activePlayer;
    private MemoryStream? _activeSoundStream;

    public MainForm(string? initialPath)
    {
        Text = "Universal Theme Studio — Windows 10/11 Companion";
        MinimumSize = new Size(940, 620);
        Size = new Size(1020, 680);
        StartPosition = FormStartPosition.CenterScreen;
        BackColor = Color.FromArgb(11, 16, 32);
        ForeColor = Color.FromArgb(241, 245, 249);
        Font = new Font("Segoe UI", 9.5f, FontStyle.Regular);
        AllowDrop = true;

        DragEnter += (_, e) =>
        {
            if (e.Data?.GetDataPresent(DataFormats.FileDrop) == true)
            {
                e.Effect = DragDropEffects.Copy;
            }
        };
        DragDrop += (_, e) =>
        {
            if (e.Data?.GetData(DataFormats.FileDrop) is string[] files && files.Length > 0)
            {
                LoadPackageFile(files[0]);
            }
        };

        // Top Toolbar
        var topPanel = new Panel
        {
            Dock = DockStyle.Top,
            Height = 68,
            Padding = new Padding(18, 12, 18, 10),
            BackColor = Color.FromArgb(17, 24, 46)
        };

        var headerTitle = new Label
        {
            Text = "Universal Theme Studio — Windows Companion",
            Font = new Font("Segoe UI Semibold", 13.5f, FontStyle.Bold),
            ForeColor = Color.White,
            AutoSize = true,
            Location = new Point(18, 12)
        };

        var headerSub = new Label
        {
            Text = "Drop or open .uts-bundle.zip, .uts.json, or .theme packages exported from Android",
            Font = new Font("Segoe UI", 8.8f),
            ForeColor = Color.FromArgb(148, 163, 184),
            AutoSize = true,
            Location = new Point(18, 38)
        };

        var rightButtonsPanel = new FlowLayoutPanel
        {
            Dock = DockStyle.Right,
            Width = 392,
            FlowDirection = FlowDirection.LeftToRight,
            WrapContents = false,
            Padding = new Padding(0, 3, 0, 0),
            BackColor = Color.Transparent
        };

        var openBtn = CreateStyledButton("Open Bundle / Theme...", Color.FromArgb(59, 130, 246), Color.White);
        openBtn.Size = new Size(188, 38);
        openBtn.Margin = new Padding(0, 0, 10, 0);
        openBtn.Click += (_, _) => BrowseAndOpenFile();

        var winSoundSettingsBtn = CreateStyledButton("Windows Sound Settings", Color.FromArgb(30, 41, 69), Color.FromArgb(226, 232, 240));
        winSoundSettingsBtn.Size = new Size(184, 38);
        winSoundSettingsBtn.Margin = new Padding(0);
        winSoundSettingsBtn.Click += (_, _) => OpenWindowsSoundPanel();

        rightButtonsPanel.Controls.AddRange(new Control[] { openBtn, winSoundSettingsBtn });
        topPanel.Controls.AddRange(new Control[] { rightButtonsPanel, headerTitle, headerSub });

        // Status Bar
        var statusStrip = new Panel
        {
            Dock = DockStyle.Bottom,
            Height = 36,
            BackColor = Color.FromArgb(15, 22, 42),
            Padding = new Padding(16, 8, 16, 6)
        };
        _statusLabel = new Label
        {
            Dock = DockStyle.Fill,
            ForeColor = Color.FromArgb(125, 211, 252),
            Text = "Ready — open a .uts-bundle.zip, .uts.json, or .theme file to preview and apply on Windows 10/11.",
            TextAlign = ContentAlignment.MiddleLeft
        };
        statusStrip.Controls.Add(_statusLabel);

        // Main Split Layout
        var split = new SplitContainer
        {
            Dock = DockStyle.Fill,
            SplitterDistance = 335,
            BackColor = Color.FromArgb(11, 16, 32)
        };
        split.Panel1.Padding = new Padding(16, 14, 8, 14);
        split.Panel2.Padding = new Padding(10, 14, 16, 14);

        // Left Pane: Themes + Sound Pack Slots
        var leftLayout = new TableLayoutPanel
        {
            Dock = DockStyle.Fill,
            RowCount = 5,
            ColumnCount = 1
        };
        leftLayout.RowStyles.Add(new RowStyle(SizeType.Absolute, 26));
        leftLayout.RowStyles.Add(new RowStyle(SizeType.Percent, 58));
        leftLayout.RowStyles.Add(new RowStyle(SizeType.Absolute, 30));
        leftLayout.RowStyles.Add(new RowStyle(SizeType.Percent, 42));
        leftLayout.RowStyles.Add(new RowStyle(SizeType.Absolute, 44));

        var themesHeading = new Label
        {
            Text = "LOADED THEMES",
            Font = new Font("Segoe UI Semibold", 8.5f, FontStyle.Bold),
            ForeColor = Color.FromArgb(148, 163, 184),
            Dock = DockStyle.Fill,
            TextAlign = ContentAlignment.BottomLeft
        };

        _themeListBox = new ListBox
        {
            Dock = DockStyle.Fill,
            BackColor = Color.FromArgb(20, 28, 52),
            ForeColor = Color.White,
            BorderStyle = BorderStyle.FixedSingle,
            ItemHeight = 26,
            Font = new Font("Segoe UI", 9.5f)
        };
        _themeListBox.SelectedIndexChanged += (_, _) => RenderSelectedTheme();

        var soundsHeading = new Label
        {
            Text = "BUNDLED SOUND PACK AUDIO (.WAV)",
            Font = new Font("Segoe UI Semibold", 8.5f, FontStyle.Bold),
            ForeColor = Color.FromArgb(148, 163, 184),
            Dock = DockStyle.Fill,
            TextAlign = ContentAlignment.BottomLeft
        };

        _soundListBox = new ListBox
        {
            Dock = DockStyle.Fill,
            BackColor = Color.FromArgb(20, 28, 52),
            ForeColor = Color.FromArgb(224, 242, 254),
            BorderStyle = BorderStyle.FixedSingle,
            ItemHeight = 24,
            Font = new Font("Segoe UI", 9f)
        };

        var soundBtnRow = new FlowLayoutPanel
        {
            Dock = DockStyle.Fill,
            FlowDirection = FlowDirection.LeftToRight,
            Padding = new Padding(0, 6, 0, 0)
        };
        _playSoundButton = CreateStyledButton("Play Audio", Color.FromArgb(124, 92, 255), Color.White);
        _playSoundButton.Size = new Size(124, 34);
        _playSoundButton.Click += (_, _) => PlaySelectedSound();

        _openSoundsFolderButton = CreateStyledButton("Sounds Folder", Color.FromArgb(30, 41, 69), Color.White);
        _openSoundsFolderButton.Size = new Size(132, 34);
        _openSoundsFolderButton.Click += (_, _) => OpenExtractedSoundsFolder();

        soundBtnRow.Controls.AddRange(new Control[] { _playSoundButton, _openSoundsFolderButton });

        leftLayout.Controls.Add(themesHeading, 0, 0);
        leftLayout.Controls.Add(_themeListBox, 0, 1);
        leftLayout.Controls.Add(soundsHeading, 0, 2);
        leftLayout.Controls.Add(_soundListBox, 0, 3);
        leftLayout.Controls.Add(soundBtnRow, 0, 4);
        split.Panel1.Controls.Add(leftLayout);

        // Right Pane: Visual Preview + Metadata + Apply Controls
        var rightCard = new Panel
        {
            Dock = DockStyle.Fill,
            BackColor = Color.FromArgb(18, 26, 48),
            Padding = new Padding(18)
        };

        _previewBox = new PictureBox
        {
            Dock = DockStyle.Top,
            Height = 248,
            SizeMode = PictureBoxSizeMode.Zoom,
            BackColor = Color.FromArgb(12, 18, 34)
        };

        var infoPanel = new Panel
        {
            Dock = DockStyle.Fill,
            Padding = new Padding(0, 14, 0, 0)
        };

        _titleLabel = new Label
        {
            Text = "No Theme Loaded Yet",
            Font = new Font("Segoe UI Semibold", 15f, FontStyle.Bold),
            ForeColor = Color.White,
            AutoSize = true,
            Location = new Point(0, 8)
        };

        _metaLabel = new Label
        {
            Text = "Click 'Open Bundle / Theme...' above or drag a .uts-bundle.zip directly onto this window.",
            Font = new Font("Segoe UI", 9.5f),
            ForeColor = Color.FromArgb(148, 163, 184),
            AutoSize = true,
            MaximumSize = new Size(560, 48),
            Location = new Point(0, 42)
        };

        _glassLabel = new Label
        {
            Text = "Liquid Glass Material: Blur 55% • Frosted Opacity 72%",
            Font = new Font("Segoe UI Semibold", 9.2f),
            ForeColor = Color.FromArgb(56, 189, 248),
            AutoSize = true,
            Location = new Point(0, 86)
        };

        var swatchRow = new FlowLayoutPanel
        {
            Location = new Point(0, 114),
            Size = new Size(340, 36),
            FlowDirection = FlowDirection.LeftToRight
        };
        _swatch1 = CreateSwatchPanel(Color.FromArgb(59, 130, 246));
        _swatch2 = CreateSwatchPanel(Color.FromArgb(124, 92, 255));
        _swatch3 = CreateSwatchPanel(Color.FromArgb(6, 214, 160));
        swatchRow.Controls.AddRange(new Control[] { _swatch1, _swatch2, _swatch3 });

        _darkModeCheck = new CheckBox
        {
            Text = "Apply Windows 10/11 Dark Mode (System + Apps)",
            Checked = true,
            AutoSize = true,
            ForeColor = Color.White,
            Location = new Point(0, 158)
        };
        _transparencyCheck = new CheckBox
        {
            Text = "Enable Windows Mica / Acrylic Transparency Effects",
            Checked = true,
            AutoSize = true,
            ForeColor = Color.White,
            Location = new Point(0, 184)
        };
        _extractSoundsCheck = new CheckBox
        {
            Text = "Extract bundled Custom Sound Pack (.wav) to LocalAppData",
            Checked = true,
            AutoSize = true,
            ForeColor = Color.White,
            Location = new Point(0, 210)
        };

        _applyButton = CreateStyledButton("Apply Selected Theme to Windows 10/11", Color.FromArgb(16, 185, 129), Color.FromArgb(6, 16, 28));
        _applyButton.Font = new Font("Segoe UI Semibold", 10.5f, FontStyle.Bold);
        _applyButton.Size = new Size(340, 44);
        _applyButton.Location = new Point(0, 244);
        _applyButton.Enabled = false;
        _applyButton.Click += (_, _) => ApplySelectedThemeToWindows();

        infoPanel.Controls.AddRange(new Control[]
        {
            _titleLabel, _metaLabel, _glassLabel, swatchRow,
            _darkModeCheck, _transparencyCheck, _extractSoundsCheck, _applyButton
        });

        rightCard.Controls.Add(infoPanel);
        rightCard.Controls.Add(_previewBox);
        split.Panel2.Controls.Add(rightCard);

        Controls.Add(split);
        Controls.Add(topPanel);
        Controls.Add(statusStrip);

        SeedBuiltInStarterPreview();

        if (!string.IsNullOrWhiteSpace(initialPath))
        {
            Shown += (_, _) => LoadPackageFile(initialPath);
        }
    }

    private static Button CreateStyledButton(string text, Color backColor, Color foreColor)
    {
        var btn = new Button
        {
            Text = text,
            BackColor = backColor,
            ForeColor = foreColor,
            FlatStyle = FlatStyle.Flat,
            Cursor = Cursors.Hand,
            Font = new Font("Segoe UI Semibold", 9.2f, FontStyle.Bold)
        };
        btn.FlatAppearance.BorderSize = 0;
        return btn;
    }

    private static Panel CreateSwatchPanel(Color color)
    {
        return new Panel
        {
            Size = new Size(30, 30),
            BackColor = color,
            Margin = new Padding(0, 0, 10, 0)
        };
    }

    private void SeedBuiltInStarterPreview()
    {
        _themes.Add(new LoadedThemeItem
        {
            Name = "Liquid Aurora Glass (Starter)",
            Creator = "Universal Theme Studio",
            Description = "Open any .uts-bundle.zip or .uts.json exported from your Android phone to apply your custom themes & sounds here.",
            Category = "GLASSMORPHISM",
            PrimaryHex = "#3B82F6",
            SecondaryHex = "#7C5CFF",
            TertiaryHex = "#06D6A0",
            GlassBlurIntensity = 0.65,
            GlassOpacity = 0.68
        });
        RefreshLists();
    }

    private void BrowseAndOpenFile()
    {
        using var dialog = new OpenFileDialog
        {
            Title = "Open Universal Theme Studio Bundle or Theme",
            Filter = "Theme Studio Packages (*.zip;*.uts.json;*.json;*.theme)|*.zip;*.uts.json;*.json;*.theme|All Files (*.*)|*.*"
        };
        if (dialog.ShowDialog(this) == DialogResult.OK)
        {
            LoadPackageFile(dialog.FileName);
        }
    }

    private void LoadPackageFile(string path)
    {
        try
        {
            string ext = Path.GetExtension(path).ToLowerInvariant();
            _themes.Clear();
            _sounds.Clear();

            if (ext == ".zip")
            {
                LoadZipBundle(path);
            }
            else if (ext == ".json")
            {
                string raw = File.ReadAllText(path, Encoding.UTF8);
                var parsed = ParseUtsThemeJson(raw, null);
                if (parsed != null) _themes.Add(parsed);
            }
            else if (ext == ".theme")
            {
                string ini = File.ReadAllText(path, Encoding.UTF8);
                _themes.Add(new LoadedThemeItem
                {
                    Name = Path.GetFileNameWithoutExtension(path),
                    Creator = "Windows .theme File",
                    Description = "Native Windows 10/11 theme ready to apply immediately.",
                    Category = "WINDOWS_11",
                    RawWindowsThemeIni = ini
                });
            }
            else
            {
                SetStatus("Unsupported file type. Choose a .uts-bundle.zip, .uts.json, or .theme file.");
                return;
            }

            if (_themes.Count == 0 && _sounds.Count == 0)
            {
                SetStatus("No valid Universal Theme Studio themes or sound packs found in the selected file.");
                SeedBuiltInStarterPreview();
                return;
            }

            RefreshLists();
            SetStatus($"Loaded {_themes.Count} theme(s) and {_sounds.Count} audio file(s) from {Path.GetFileName(path)}.");
        }
        catch (Exception ex)
        {
            SetStatus($"Could not open file: {ex.Message}");
        }
    }

    private void LoadZipBundle(string zipPath)
    {
        using var archive = ZipFile.OpenRead(zipPath);
        var thumbnailsByStem = new Dictionary<string, byte[]>(StringComparer.OrdinalIgnoreCase);

        foreach (var entry in archive.Entries)
        {
            if (string.IsNullOrEmpty(entry.Name)) continue;
            string norm = entry.FullName.Replace('\\', '/');
            if (norm.Contains("..") || Path.IsPathRooted(norm)) continue;

            if (norm.StartsWith("thumbnails/", StringComparison.OrdinalIgnoreCase) &&
                norm.EndsWith(".png", StringComparison.OrdinalIgnoreCase) &&
                entry.Length <= 6 * 1024 * 1024)
            {
                using var ms = new MemoryStream();
                using var s = entry.Open();
                s.CopyTo(ms);
                string stem = Path.GetFileNameWithoutExtension(entry.Name);
                thumbnailsByStem[stem] = ms.ToArray();
            }
        }

        foreach (var entry in archive.Entries)
        {
            if (string.IsNullOrEmpty(entry.Name)) continue;
            string norm = entry.FullName.Replace('\\', '/');
            if (norm.Contains("..") || Path.IsPathRooted(norm)) continue;

            if (norm.EndsWith(".uts.json", StringComparison.OrdinalIgnoreCase) && entry.Length <= 128_000)
            {
                using var reader = new StreamReader(entry.Open(), Encoding.UTF8);
                string json = reader.ReadToEnd();
                string stem = entry.Name.EndsWith(".uts.json", StringComparison.OrdinalIgnoreCase)
                    ? entry.Name[..^".uts.json".Length]
                    : Path.GetFileNameWithoutExtension(entry.Name);
                thumbnailsByStem.TryGetValue(stem, out var thumbBytes);
                var parsed = ParseUtsThemeJson(json, thumbBytes);
                if (parsed != null) _themes.Add(parsed);
            }
            else if (norm.StartsWith("sounds/", StringComparison.OrdinalIgnoreCase) &&
                     (norm.EndsWith(".wav", StringComparison.OrdinalIgnoreCase) ||
                      norm.EndsWith(".mp3", StringComparison.OrdinalIgnoreCase) ||
                      norm.EndsWith(".ogg", StringComparison.OrdinalIgnoreCase)) &&
                     entry.Length <= 8 * 1024 * 1024)
            {
                using var ms = new MemoryStream();
                using var s = entry.Open();
                s.CopyTo(ms);
                string[] parts = norm.Split('/');
                string packFolder = parts.Length >= 2 ? parts[1] : "Sound Pack";
                string fileLower = entry.Name.ToLowerInvariant();
                string slotLabel = fileLower.StartsWith("ringtone") ? "Ringtone"
                    : fileLower.StartsWith("ui_click") ? "UI Click"
                    : "Notification";

                _sounds.Add(new LoadedSoundItem
                {
                    PackName = packFolder,
                    SlotLabel = slotLabel,
                    FileName = entry.Name,
                    AudioBytes = ms.ToArray()
                });
            }
        }
    }

    private static LoadedThemeItem? ParseUtsThemeJson(string json, byte[]? thumbBytes)
    {
        using var doc = JsonDocument.Parse(json);
        var root = doc.RootElement;
        if (!root.TryGetProperty("name", out var nameProp)) return null;

        var item = new LoadedThemeItem
        {
            Name = nameProp.GetString() ?? "Custom Theme",
            Creator = root.TryGetProperty("creator", out var c) ? c.GetString() ?? "Studio Creator" : "Studio Creator",
            Description = root.TryGetProperty("description", out var d) ? d.GetString() ?? "" : "",
            Category = root.TryGetProperty("category", out var cat) ? cat.GetString() ?? "CUSTOM" : "CUSTOM",
            ThumbnailPngBytes = thumbBytes
        };

        if (root.TryGetProperty("palette", out var pal))
        {
            if (pal.TryGetProperty("primary", out var p1)) item.PrimaryHex = p1.GetString() ?? item.PrimaryHex;
            if (pal.TryGetProperty("secondary", out var p2)) item.SecondaryHex = p2.GetString() ?? item.SecondaryHex;
            if (pal.TryGetProperty("tertiary", out var p3)) item.TertiaryHex = p3.GetString() ?? item.TertiaryHex;
        }
        if (root.TryGetProperty("components", out var comp))
        {
            if (comp.TryGetProperty("iconShape", out var shape)) item.IconShape = shape.GetString() ?? item.IconShape;
            if (comp.TryGetProperty("soundProfile", out var sp)) item.SoundProfile = sp.GetString() ?? item.SoundProfile;
        }
        if (root.TryGetProperty("liquidGlass", out var glass))
        {
            if (glass.TryGetProperty("blurIntensity", out var blur)) item.GlassBlurIntensity = blur.GetDouble();
            if (glass.TryGetProperty("frostedOpacity", out var op)) item.GlassOpacity = op.GetDouble();
        }
        return item;
    }

    private void RefreshLists()
    {
        _themeListBox.Items.Clear();
        foreach (var t in _themes) _themeListBox.Items.Add(t);
        if (_themeListBox.Items.Count > 0) _themeListBox.SelectedIndex = 0;

        _soundListBox.Items.Clear();
        foreach (var s in _sounds) _soundListBox.Items.Add(s);
        if (_soundListBox.Items.Count > 0) _soundListBox.SelectedIndex = 0;

        _playSoundButton.Enabled = _sounds.Count > 0;
        _applyButton.Enabled = _themes.Count > 0;
    }

    private void RenderSelectedTheme()
    {
        if (_themeListBox.SelectedItem is not LoadedThemeItem theme) return;

        _titleLabel.Text = theme.Name;
        _metaLabel.Text = $"by {theme.Creator} • {theme.Category} • Shape: {theme.IconShape}\n{theme.Description}";
        _glassLabel.Text = $"Liquid Glass: Blur {(int)Math.Round(theme.GlassBlurIntensity * 100)}%  •  Frosted Opacity {(int)Math.Round(theme.GlassOpacity * 100)}%  •  Audio: {theme.SoundProfile}";

        var c1 = ParseHexColor(theme.PrimaryHex, Color.FromArgb(59, 130, 246));
        var c2 = ParseHexColor(theme.SecondaryHex, Color.FromArgb(124, 92, 255));
        var c3 = ParseHexColor(theme.TertiaryHex, Color.FromArgb(6, 214, 160));
        _swatch1.BackColor = c1;
        _swatch2.BackColor = c2;
        _swatch3.BackColor = c3;

        _previewBox.Image?.Dispose();
        if (theme.ThumbnailPngBytes != null && theme.ThumbnailPngBytes.Length > 0)
        {
            using var ms = new MemoryStream(theme.ThumbnailPngBytes);
            using var img = Image.FromStream(ms);
            _previewBox.Image = new Bitmap(img);
        }
        else
        {
            _previewBox.Image = RenderFallbackPreviewBitmap(theme, c1, c2, c3);
        }
    }

    private static Bitmap RenderFallbackPreviewBitmap(LoadedThemeItem theme, Color c1, Color c2, Color c3)
    {
        var bmp = new Bitmap(600, 320);
        using var g = Graphics.FromImage(bmp);
        g.SmoothingMode = SmoothingMode.AntiAlias;
        using var grad = new LinearGradientBrush(new Rectangle(0, 0, 600, 320), c1, c2, 32f);
        g.FillRectangle(grad, 0, 0, 600, 320);

        int frostAlpha = (int)Math.Clamp(theme.GlassOpacity * 220, 70, 230);
        using var glassBrush = new SolidBrush(Color.FromArgb(frostAlpha, 14, 21, 38));
        using var borderPen = new Pen(Color.FromArgb(165, 255, 255, 255), 1.5f);
        var cardRect = new Rectangle(40, 64, 520, 192);
        g.FillRectangle(glassBrush, cardRect);
        g.DrawRectangle(borderPen, cardRect);

        using var titleFont = new Font("Segoe UI Semibold", 20f, FontStyle.Bold);
        using var subFont = new Font("Segoe UI", 11f);
        g.DrawString(theme.Name, titleFont, Brushes.White, new PointF(64, 96));
        g.DrawString($"{theme.PrimaryHex}  •  {theme.SecondaryHex}  •  {theme.TertiaryHex}", subFont, Brushes.LightGray, new PointF(64, 144));
        g.DrawString($"Blur {(int)(theme.GlassBlurIntensity * 100)}% • Frosted Opacity {(int)(theme.GlassOpacity * 100)}%", subFont, Brushes.SkyBlue, new PointF(64, 180));

        using var dot3 = new SolidBrush(c3);
        g.FillEllipse(dot3, 490, 96, 38, 38);
        return bmp;
    }

    private void PlaySelectedSound()
    {
        if (_soundListBox.SelectedItem is not LoadedSoundItem sound) return;
        try
        {
            if (!sound.FileName.EndsWith(".wav", StringComparison.OrdinalIgnoreCase))
            {
                string tempFile = Path.Combine(Path.GetTempPath(), $"uts_preview_{sound.FileName}");
                File.WriteAllBytes(tempFile, sound.AudioBytes);
                Process.Start(new ProcessStartInfo(tempFile) { UseShellExecute = true });
                SetStatus($"Opened {sound.FileName} in default Windows media player.");
                return;
            }

            _activePlayer?.Stop();
            _activePlayer?.Dispose();
            _activeSoundStream?.Dispose();
            _activeSoundStream = new MemoryStream(sound.AudioBytes);
            _activePlayer = new SoundPlayer(_activeSoundStream);
            _activePlayer.Play();
            SetStatus($"Playing {sound.PackName} — {sound.SlotLabel} ({sound.FileName})");
        }
        catch (Exception ex)
        {
            SetStatus($"Audio preview failed: {ex.Message}");
        }
    }

    private void ApplySelectedThemeToWindows()
    {
        if (_themeListBox.SelectedItem is not LoadedThemeItem theme) return;
        try
        {
            string appDataRoot = Path.Combine(
                Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData),
                "UniversalThemeStudio"
            );
            string themesDir = Path.Combine(appDataRoot, "Themes");
            string soundsDir = Path.Combine(appDataRoot, "Sounds");
            Directory.CreateDirectory(themesDir);
            Directory.CreateDirectory(soundsDir);

            // 1. Apply Windows 10/11 Personalize Registry keys (Dark/Light Mode + Mica/Acrylic Transparency)
            using (var key = Registry.CurrentUser.CreateSubKey(@"Software\Microsoft\Windows\CurrentVersion\Themes\Personalize"))
            {
                int lightVal = _darkModeCheck.Checked ? 0 : 1;
                key.SetValue("AppsUseLightTheme", lightVal, RegistryValueKind.DWord);
                key.SetValue("SystemUsesLightTheme", lightVal, RegistryValueKind.DWord);
                key.SetValue("EnableTransparency", _transparencyCheck.Checked ? 1 : 0, RegistryValueKind.DWord);
            }

            // 2. Extract bundled sound pack WAVs if present
            int extractedSounds = 0;
            if (_extractSoundsCheck.Checked && _sounds.Count > 0)
            {
                foreach (var s in _sounds)
                {
                    string safePack = SanitizeFileName(s.PackName);
                    string targetDir = Path.Combine(soundsDir, safePack);
                    Directory.CreateDirectory(targetDir);
                    string dest = Path.Combine(targetDir, SanitizeFileName(s.FileName));
                    File.WriteAllBytes(dest, s.AudioBytes);
                    extractedSounds++;
                }
            }

            // 3. Write native Windows .theme file and launch it via ShellExecute
            string safeName = SanitizeFileName(theme.Name);
            string themePath = Path.Combine(themesDir, $"{safeName}.theme");
            string iniContent = theme.RawWindowsThemeIni ?? GenerateWindowsThemeIni(theme, _darkModeCheck.Checked, _transparencyCheck.Checked);
            File.WriteAllText(themePath, iniContent, Encoding.UTF8);

            Process.Start(new ProcessStartInfo(themePath) { UseShellExecute = true });

            string soundMsg = extractedSounds > 0 ? $" + extracted {extractedSounds} sound(s) to {soundsDir}" : "";
            SetStatus($"Applied \"{theme.Name}\" to Windows 10/11{soundMsg}!");
        }
        catch (Exception ex)
        {
            SetStatus($"Apply failed: {ex.Message}");
        }
    }

    private static string GenerateWindowsThemeIni(LoadedThemeItem theme, bool darkMode, bool transparency)
    {
        var accent = ParseHexColor(theme.PrimaryHex, Color.FromArgb(59, 130, 246));
        string winColor = $"0XC4{accent.R:X2}{accent.G:X2}{accent.B:X2}";
        string mode = darkMode ? "Dark" : "Light";

        return $"""
; Generated by Universal Theme Studio Windows Companion
[Theme]
DisplayName={theme.Name}
SetLogonBackground=0

[Control Panel\Desktop]
Wallpaper=%SystemRoot%\web\wallpaper\Windows\img0.jpg
TileWallpaper=0
WallpaperStyle=10

[VisualStyles]
Path=%SystemRoot%\resources\themes\Aero\Aero.msstyles
ColorStyle=NormalColor
Size=NormalSize
AutoColorization=0
ColorizationColor={winColor}
SystemMode={mode}
AppMode={mode}
Transparency={(transparency ? 1 : 0)}

[Control Panel\Colors]
Background={(darkMode ? "10 14 26" : "244 247 252")}
Hilight={accent.R} {accent.G} {accent.B}
HotTrackingColor={accent.R} {accent.G} {accent.B}

[MasterThemeSelector]
MTSM=RJSPBS
""";
    }

    private void OpenWindowsSoundPanel()
    {
        try
        {
            Process.Start(new ProcessStartInfo("control.exe", "mmsys.cpl,,2") { UseShellExecute = true });
        }
        catch (Exception ex)
        {
            SetStatus($"Could not open Windows Sound settings: {ex.Message}");
        }
    }

    private void OpenExtractedSoundsFolder()
    {
        string soundsDir = Path.Combine(
            Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData),
            "UniversalThemeStudio",
            "Sounds"
        );
        Directory.CreateDirectory(soundsDir);
        Process.Start(new ProcessStartInfo("explorer.exe", soundsDir) { UseShellExecute = true });
    }

    private static Color ParseHexColor(string? hex, Color fallback)
    {
        try
        {
            if (string.IsNullOrWhiteSpace(hex)) return fallback;
            return ColorTranslator.FromHtml(hex.Trim());
        }
        catch
        {
            return fallback;
        }
    }

    private static string SanitizeFileName(string raw)
    {
        var invalid = Path.GetInvalidFileNameChars();
        var sb = new StringBuilder();
        foreach (char ch in raw)
        {
            sb.Append(invalid.Contains(ch) ? '_' : ch);
        }
        string result = sb.ToString().Trim();
        return string.IsNullOrEmpty(result) ? "StudioTheme" : result;
    }

    private void SetStatus(string text)
    {
        _statusLabel.Text = text;
    }
}
