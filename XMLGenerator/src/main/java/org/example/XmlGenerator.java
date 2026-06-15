package org.example;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.awt.datatransfer.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.List;
import java.util.Base64;

public class XmlGenerator extends JFrame {

    // ── Палитра ───────────────────────────────────────────────────
    static final Color BG       = new Color(234, 237, 245);
    static final Color CARD     = Color.WHITE;
    static final Color ACCENT   = new Color(52, 108, 200);
    static final Color ACCENT_H = new Color(36,  84, 164);
    static final Color GREEN    = new Color(38, 155, 72);
    static final Color GREEN_H  = new Color(26, 118, 54);
    static final Color RED      = new Color(177, 71, 71);
    static final Color RED_H    = new Color(158, 28,  28);
    static final Color GRAY_C   = new Color( 90,  95, 112);
    static final Color GRAY_H   = new Color( 60,  65,  82);
    static final Color BORDER_C = new Color(205, 210, 222);
    static final Color HANDLE_C = new Color(185, 192, 212);
    static final Color DRAG_BG  = new Color(87, 112, 160);
    static final Color TEXT_C   = new Color( 26,  30,  46);
    static final Color LABEL_C  = new Color( 68,  74,  96);
    static final Font  F_NORM   = new Font("SansSerif", Font.PLAIN, 12);
    static final Font  F_BOLD   = new Font("SansSerif", Font.BOLD,  12);
    static final Font  F_MONO   = new Font("Monospaced", Font.PLAIN, 12);

    // ── Поля формы ────────────────────────────────────────────────
    private JCheckBox cbGoodMarking;     private JTextField tfGoodMarking;
    private JCheckBox cbName;            private JTextField tfName;
    private JCheckBox cbMarkType;        private JTextField tfMarkType;
    private JCheckBox cbBarCode;
    private JTextField tfBarCodeCode, tfBarCodeMarked, tfBarCodeCount, tfBarCodeDefaultCode;
    private JCheckBox cbProductType;     private JTextField tfProductType;
    private JCheckBox cbVat;             private JTextField tfVat;
    private JCheckBox cbWeight;          private JTextField tfWeight;
    private JCheckBox cbGroup;           private JTextField tfGroupId;
    private JCheckBox cbMeasureType;
    private JTextField tfMeasureTypeId, tfMeasureTypeName, tfMeasureTypeRcum;
    private JCheckBox cbFfdTag;          private JTextField tfFfdTag;
    private JCheckBox cbManufacturer;
    private JTextField tfManufacturerId, tfManufacturerName;
    private JCheckBox cbLocationOnShelf; private JTextField tfLocationOnShelf;
    private JCheckBox cbErpCode;         private JTextField tfErpCode;
    private JCheckBox cbChild;           private JTextField tfChild;
    private JCheckBox cbAgeLimit;        private JTextField tfAgeLimit;
    private JCheckBox cbFullname;        private JTextField tfFullname;

    private JCheckBox cbTraceable;  private JTextField tfTraceable;
    private JCheckBox cbDeclared;   private JTextField tfDeclared;
    private JCheckBox cbPrecision;  private JTextField tfPrecision;

    private JCheckBox cbExcise;        private JTextField tfExcise;
    private JCheckBox cbExciseBottles;
    private JTextField tfBottleVolume, tfBottleCount;
    private JTextField tfBarcodes, tfDefaultBarcode, tfAlcocodes;
    private JTextField tfBottlePriceBeginDate, tfBottlePriceEndDate, tfBottlePriceValue;

    private JCheckBox cbDenyPrint;           private JTextField tfDenyPrint;
    private JCheckBox cbAmountInPackage;     private JTextField tfAmountInPackage;
    private JCheckBox cbAlcoholicContent;    private JTextField tfAlcoholicContent;
    private JCheckBox cbAlcoholicType;       private JTextField tfAlcoholicType;
    private JCheckBox cbVolumeProp;          private JTextField tfVolumeProp;
    private JCheckBox cbVetinspection;       private JTextField tfVetinspection;
    private JCheckBox cbCheckOnRemains;      private JTextField tfCheckOnRemains;
    private JCheckBox cbUseByDate;           private JTextField tfUseByDate;
    private JCheckBox cbConsignment;         private JTextField tfConsignment;
    private JCheckBox cbAlcocodesEmpty;      private JTextField tfAlcocodesEmptyValue;
    private JCheckBox cbCheckForFreeBalance; private JTextField tfCheckForFreeBalance;

    private JCheckBox cbPriceEntry1;
    private JTextField tfPrice1, tfCurrency1, tfBeginDate1, tfEndDate1,
                       tfNumber1, tfTemplateFormat1, tfDeptNum1, tfDeptName1;
    private JCheckBox cbPriceEntry2;
    private JTextField tfPrice2, tfCurrency2, tfBeginDate2, tfEndDate2,
                       tfNumber2, tfDeptNum2, tfDeptName2;

    private JCheckBox cbWholesaleLevels;        private JTextField tfWholesaleLevelsMarking;
    private JCheckBox cbMinPriceRestriction;
    private JTextField tfMprId, tfMprSubjectType, tfMprSubjectCode, tfMprType, tfMprValue;
    private JTextField tfMprSinceDate, tfMprTillDate, tfMprDeleted;
    private JCheckBox cbExtraGoods;
    private JTextField tfExtraGoodsMarking, tfExtraGoodMarking,
                       tfExtraGoodBarcode, tfExtraGoodQuantity;

    // ── Блоки и результат ─────────────────────────────────────────
    private final List<BlockData> allBlocks = new ArrayList<>();
    private JPanel blocksPanel;
    private JTextArea xmlResultArea, base64ResultArea;

    // =============================================================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
            catch (Exception ignored) {}
            UIManager.put("Button.gradient",       new ArrayList<>());
            UIManager.put("ToggleButton.gradient", new ArrayList<>());
            new XmlGenerator().setVisible(true);
        });
    }

    public XmlGenerator() {
        setTitle("Генератор XML 2");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1160, 980);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);
        buildUI();
        loadDefaults();
    }

    // =============================================================
    //  Главный UI
    // =============================================================
    private void buildUI() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(BG);
        content.setBorder(new EmptyBorder(18, 20, 24, 20));

        content.add(centeredRow(titleLabel("⚙  Генератор XML")));
        content.add(vgap(14));

        JPanel typeRow = flow(CARD);
        typeRow.add(boldLabel("Тип:"));
        typeRow.add(Box.createHorizontalStrut(8));
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Алконабор"});
        typeCombo.setFont(F_NORM); typeCombo.setBackground(CARD);
        typeCombo.addActionListener(e -> loadDefaults());
        typeRow.add(typeCombo);
        content.add(leftWrap(typeRow, BG));
        content.add(vgap(10));

        // blocksPanel создаётся до секций — нужен для регистрации drag
        blocksPanel = new JPanel();
        blocksPanel.setLayout(new BoxLayout(blocksPanel, BoxLayout.Y_AXIS));
        blocksPanel.setBackground(BG);
        blocksPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        blocksPanel.add(buildBasicSection());
        blocksPanel.add(buildPluginProps1Section());
        blocksPanel.add(buildExciseSection());
        blocksPanel.add(buildPluginProps2Section());
        blocksPanel.add(buildPricesSection());
        blocksPanel.add(buildAdditionalSection());

        content.add(blocksPanel);
        content.add(vgap(12));

        // Кнопка «Создать новый блок»
        content.add(centeredRow(flatBtn("  ＋  Создать новый блок  ", GREEN, GREEN_H, e -> addNewBlock())));
        content.add(vgap(20));

        // Генерация XML
        content.add(centeredRow(flatBtn("  Сгенерировать XML  ", ACCENT, ACCENT_H, e -> onGenerateXml())));
        content.add(vgap(14));

        // Заголовок XML + кнопка «Скопировать XML»
        JPanel xmlLabelRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        xmlLabelRow.setBackground(BG);
        xmlLabelRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        xmlLabelRow.add(sectionLabel("Результат XML:"));
        xmlLabelRow.add(flatBtn("  Скопировать XML  ", GRAY_C, GRAY_H, e -> onCopyXml()));
        content.add(xmlLabelRow);
        content.add(vgap(5));
        xmlResultArea = resultArea(false);
        content.add(resultScroll(xmlResultArea, 185));
        content.add(vgap(16));

        content.add(centeredRow(flatBtn("  Конвертировать в Base64  ", ACCENT, ACCENT_H, e -> onConvertBase64())));
        content.add(vgap(14));
        content.add(sectionLabel("Результат Base64:")); content.add(vgap(5));
        base64ResultArea = resultArea(true);
        content.add(resultScroll(base64ResultArea, 120)); content.add(vgap(12));
        content.add(centeredRow(flatBtn("  Скопировать Base64  ", GRAY_C, GRAY_H, e -> onCopy())));
        content.add(vgap(16));

        JScrollPane main = new JScrollPane(content);
        main.setBorder(null);
        main.getVerticalScrollBar().setUnitIncrement(18);
        main.setBackground(BG);
        add(main);
    }

    // =============================================================
    //  cardBlock — создаёт блок-секцию с заголовком, drag, полями
    // =============================================================
    private BlockData cardBlock(String title) {
        BlockData bd = new BlockData();

        bd.rows = new JPanel();
        bd.rows.setLayout(new BoxLayout(bd.rows, BoxLayout.Y_AXIS));
        bd.rows.setBackground(CARD);
        bd.rows.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Редактируемый заголовок
        JTextField titleField = new JTextField(title);
        titleField.setFont(new Font("SansSerif", Font.BOLD, 13));
        titleField.setForeground(ACCENT);
        titleField.setBackground(new Color(240, 244, 255));
        titleField.setBorder(new CompoundBorder(
            new LineBorder(new Color(180, 200, 235), 1, true),
            new EmptyBorder(2, 6, 2, 6)));
        titleField.setPreferredSize(new Dimension(360, 26));
        titleField.setMaximumSize(new Dimension(500, 26));

        // Drag-handle для блока
        JPanel blockHandle = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(HANDLE_C);
                int cx = getWidth() / 2 - 4, cy = getHeight() / 2 - 5;
                for (int r = 0; r < 3; r++)
                    for (int c = 0; c < 2; c++)
                        g2.fillOval(cx + c * 5, cy + r * 5, 3, 3);
                g2.dispose();
            }
        };
        blockHandle.setBackground(CARD);
        blockHandle.setPreferredSize(new Dimension(22, 26));
        blockHandle.setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
        blockHandle.setToolTipText("Перетащите для перемещения блока");

        // Шапка блока: [≡] [заголовок]
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        header.setBackground(CARD);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(blockHandle);
        header.add(titleField);
        JPanel headerWrap = new JPanel(new BorderLayout());
        headerWrap.setBackground(CARD);
        headerWrap.setBorder(new EmptyBorder(0, 0, 8, 0));
        headerWrap.add(header, BorderLayout.WEST);

        // Кнопка «Добавить поле»
        JPanel addFieldRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        addFieldRow.setBackground(CARD);
        addFieldRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        addFieldRow.add(flatBtn("  ＋  Добавить поле  ", GREEN, GREEN_H, e -> addCustomFieldToBlock(bd)));

        // Содержимое блока
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(CARD);
        contentPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(bd.rows);
        contentPanel.add(Box.createVerticalStrut(8));
        contentPanel.add(addFieldRow);

        // Карточка с рамкой
        JPanel cardPanel = new JPanel(new BorderLayout());
        cardPanel.setBackground(CARD);
        cardPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardPanel.setBorder(new CompoundBorder(
            new LineBorder(BORDER_C, 1, true),
            new EmptyBorder(10, 12, 10, 12)));
        cardPanel.add(headerWrap, BorderLayout.NORTH);
        cardPanel.add(contentPanel, BorderLayout.CENTER);

        // Внешняя обёртка с отступом снизу (spacing вместо struts в blocksPanel)
        JPanel outerWrapper = new JPanel(new BorderLayout());
        outerWrapper.setBackground(BG);
        outerWrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        outerWrapper.setBorder(new EmptyBorder(0, 0, 8, 0));
        outerWrapper.add(cardPanel, BorderLayout.CENTER);
        bd.outerWrapper = outerWrapper;

        // Drag блока внутри blocksPanel
        BlockDragger dragger = new BlockDragger(outerWrapper, blocksPanel);
        blockHandle.addMouseListener(dragger);
        blockHandle.addMouseMotionListener(dragger);

        allBlocks.add(bd);
        return bd;
    }

    // =============================================================
    //  Секции
    // =============================================================
    private JPanel buildBasicSection() {
        BlockData bd = cardBlock("Основная информация (good)");
        JPanel rows = bd.rows;

        cbGoodMarking = cb(); tfGoodMarking = tf(150);
        addRow(rows, cbGoodMarking, "good: marking-of-the-good", tfGoodMarking);

        cbName = cb(); tfName = tf(360);
        addRow(rows, cbName, "name", tfName);

        cbMarkType = cb(); tfMarkType = tf(150);
        addRow(rows, cbMarkType, "mark-type", tfMarkType);

        cbBarCode = cb();
        tfBarCodeCode = tf(110); tfBarCodeMarked = tf(55);
        tfBarCodeCount = tf(40); tfBarCodeDefaultCode = tf(55);
        JPanel br = rp(cbBarCode, "bar-code:");
        br.add(lbl("code=")); br.add(tfBarCodeCode);
        br.add(lbl("marked=")); br.add(tfBarCodeMarked);
        br.add(lbl("count=")); br.add(tfBarCodeCount);
        br.add(lbl("default=")); br.add(tfBarCodeDefaultCode);
        addDelRow(rows, br, cbBarCode);

        cbProductType = cb(); tfProductType = tf(230);
        addRow(rows, cbProductType, "product-type", tfProductType);

        cbVat = cb(); tfVat = tf(60);    addRow(rows, cbVat, "vat", tfVat);
        cbWeight = cb(); tfWeight = tf(80); addRow(rows, cbWeight, "weight", tfWeight);
        cbGroup = cb(); tfGroupId = tf(100); addRow(rows, cbGroup, "group: id", tfGroupId);

        cbMeasureType = cb();
        tfMeasureTypeId = tf(55); tfMeasureTypeName = tf(55); tfMeasureTypeRcum = tf(55);
        JPanel mr = rp(cbMeasureType, "measure-type:");
        mr.add(lbl("id=")); mr.add(tfMeasureTypeId);
        mr.add(lbl("name=")); mr.add(tfMeasureTypeName);
        mr.add(lbl("rcum=")); mr.add(tfMeasureTypeRcum);
        addDelRow(rows, mr, cbMeasureType);

        cbFfdTag = cb(); tfFfdTag = tf(60); addRow(rows, cbFfdTag, "ffd-tag-1212", tfFfdTag);

        cbManufacturer = cb(); tfManufacturerId = tf(120); tfManufacturerName = tf(230);
        JPanel mfr = rp(cbManufacturer, "manufacturer:");
        mfr.add(lbl("id=")); mfr.add(tfManufacturerId);
        mfr.add(lbl("name=")); mfr.add(tfManufacturerName);
        addDelRow(rows, mfr, cbManufacturer);

        cbLocationOnShelf = cb(); tfLocationOnShelf = tf(200);
        tfLocationOnShelf.setToolTipText("Пусто → <location-on-shelf/>  |  со значением → <location-on-shelf>...</location-on-shelf>");
        JPanel locR = rp(cbLocationOnShelf, "location-on-shelf:");
        locR.add(lbl("знач.:")); locR.add(tfLocationOnShelf);
        addDelRow(rows, locR, cbLocationOnShelf);

        cbErpCode = cb(); tfErpCode = tf(100); addRow(rows, cbErpCode, "erp-code", tfErpCode);
        cbChild = cb(); tfChild = tf(70); addRow(rows, cbChild, "child", tfChild);

        cbAgeLimit = cb(); tfAgeLimit = tf(200);
        tfAgeLimit.setToolTipText("Пусто → <age-limit/>  |  со значением → <age-limit>...</age-limit>");
        JPanel alR = rp(cbAgeLimit, "age-limit:");
        alR.add(lbl("знач.:")); alR.add(tfAgeLimit);
        addDelRow(rows, alR, cbAgeLimit);

        cbFullname = cb(); tfFullname = tf(310);
        addRow(rows, cbFullname, "fullname", tfFullname);

        return bd.outerWrapper;
    }

    private JPanel buildPluginProps1Section() {
        BlockData bd = cardBlock("Plugin-свойства (перед excise)");
        JPanel rows = bd.rows;
        cbTraceable = cb(); tfTraceable = tf(80); addRow(rows, cbTraceable, "traceable", tfTraceable);
        cbDeclared  = cb(); tfDeclared  = tf(80); addRow(rows, cbDeclared,  "declared",  tfDeclared);
        cbPrecision = cb(); tfPrecision = tf(80); addRow(rows, cbPrecision, "precision", tfPrecision);
        return bd.outerWrapper;
    }

    private JPanel buildExciseSection() {
        BlockData bd = cardBlock("Excise / Excise-Bottles");
        JPanel rows = bd.rows;

        cbExcise = cb(); tfExcise = tf(80); addRow(rows, cbExcise, "excise", tfExcise);

        cbExciseBottles = cb(); tfBottleVolume = tf(55); tfBottleCount = tf(55);
        JPanel br = rp(cbExciseBottles, "bottle:");
        br.add(lbl("volume=")); br.add(tfBottleVolume);
        br.add(lbl("count=")); br.add(tfBottleCount);
        addDelRow(rows, br, cbExciseBottles);

        tfBarcodes = tf(340); tfDefaultBarcode = tf(135);
        JPanel bc = ip();
        bc.add(lbl("barcodes (через запятую):")); bc.add(tfBarcodes);
        bc.add(lbl("default:")); bc.add(tfDefaultBarcode);
        addDelRow(rows, bc, cbExciseBottles);

        tfAlcocodes = tf(520);
        JPanel ac = ip(); ac.add(lbl("alcocodes (через запятую):")); ac.add(tfAlcocodes);
        addDelRow(rows, ac, cbExciseBottles);

        tfBottlePriceBeginDate = tf(100); tfBottlePriceEndDate = tf(100); tfBottlePriceValue = tf(60);
        JPanel pr = ip();
        pr.add(lbl("price: begin-date=")); pr.add(tfBottlePriceBeginDate);
        pr.add(lbl("end-date=")); pr.add(tfBottlePriceEndDate);
        pr.add(lbl("value=")); pr.add(tfBottlePriceValue);
        addDelRow(rows, pr, cbExciseBottles);

        return bd.outerWrapper;
    }

    private JPanel buildPluginProps2Section() {
        BlockData bd = cardBlock("Plugin-свойства (после excise-bottles)");
        JPanel rows = bd.rows;
        cbDenyPrint = cb(); tfDenyPrint = tf(80); addRow(rows, cbDenyPrint, "deny-print-to-documents", tfDenyPrint);
        cbAmountInPackage = cb(); tfAmountInPackage = tf(80); addRow(rows, cbAmountInPackage, "amount-in-package", tfAmountInPackage);
        cbAlcoholicContent = cb(); tfAlcoholicContent = tf(80); addRow(rows, cbAlcoholicContent, "alcoholic-content-percentage", tfAlcoholicContent);
        cbAlcoholicType = cb(); tfAlcoholicType = tf(80); addRow(rows, cbAlcoholicType, "alcoholic-type", tfAlcoholicType);
        cbVolumeProp = cb(); tfVolumeProp = tf(80); addRow(rows, cbVolumeProp, "volume", tfVolumeProp);
        cbVetinspection = cb(); tfVetinspection = tf(80); addRow(rows, cbVetinspection, "vetinspection", tfVetinspection);
        cbCheckOnRemains = cb(); tfCheckOnRemains = tf(80); addRow(rows, cbCheckOnRemains, "check-on-remains", tfCheckOnRemains);
        cbUseByDate = cb(); tfUseByDate = tf(80); addRow(rows, cbUseByDate, "use-by-date", tfUseByDate);
        cbConsignment = cb(); tfConsignment = tf(80); addRow(rows, cbConsignment, "consignment", tfConsignment);

        cbAlcocodesEmpty = cb(); tfAlcocodesEmptyValue = tf(200);
        tfAlcocodesEmptyValue.setToolTipText("Пусто → <alcocodes/>  |  со значением → <alcocodes>...</alcocodes>");
        JPanel acE = rp(cbAlcocodesEmpty, "alcocodes:");
        acE.add(lbl("знач.:")); acE.add(tfAlcocodesEmptyValue);
        addDelRow(rows, acE, cbAlcocodesEmpty);

        cbCheckForFreeBalance = cb(); tfCheckForFreeBalance = tf(80);
        addRow(rows, cbCheckForFreeBalance, "check-for-free-balance", tfCheckForFreeBalance);
        return bd.outerWrapper;
    }

    private JPanel buildPricesSection() {
        BlockData bd = cardBlock("Цены (price-entry)");
        JPanel rows = bd.rows;

        cbPriceEntry1 = cb(); tfPrice1 = tf(80); tfCurrency1 = tf(60);
        JPanel p1h = rp(cbPriceEntry1, "price-entry 1:");
        p1h.add(lbl("price=")); p1h.add(tfPrice1); p1h.add(lbl("currency=")); p1h.add(tfCurrency1);
        addDelRow(rows, p1h, cbPriceEntry1);

        tfBeginDate1 = tf(155); tfEndDate1 = tf(155); tfNumber1 = tf(40); tfTemplateFormat1 = tf(80);
        JPanel p1r1 = ip();
        p1r1.add(lbl("begin-date=")); p1r1.add(tfBeginDate1);
        p1r1.add(lbl("end-date=")); p1r1.add(tfEndDate1);
        p1r1.add(lbl("number=")); p1r1.add(tfNumber1);
        p1r1.add(lbl("template-format=")); p1r1.add(tfTemplateFormat1);
        addDelRow(rows, p1r1, cbPriceEntry1);

        tfDeptNum1 = tf(40); tfDeptName1 = tf(130);
        JPanel p1r2 = ip();
        p1r2.add(lbl("department: number=")); p1r2.add(tfDeptNum1); p1r2.add(lbl("name=")); p1r2.add(tfDeptName1);
        addDelRow(rows, p1r2, cbPriceEntry1);

        cbPriceEntry2 = cb(); tfPrice2 = tf(80); tfCurrency2 = tf(60);
        JPanel p2h = rp(cbPriceEntry2, "price-entry 2:");
        p2h.add(lbl("price=")); p2h.add(tfPrice2); p2h.add(lbl("currency=")); p2h.add(tfCurrency2);
        addDelRow(rows, p2h, cbPriceEntry2);

        tfBeginDate2 = tf(155); tfEndDate2 = tf(155); tfNumber2 = tf(40);
        JPanel p2r1 = ip();
        p2r1.add(lbl("begin-date=")); p2r1.add(tfBeginDate2);
        p2r1.add(lbl("end-date=")); p2r1.add(tfEndDate2);
        p2r1.add(lbl("number=")); p2r1.add(tfNumber2);
        addDelRow(rows, p2r1, cbPriceEntry2);

        tfDeptNum2 = tf(40); tfDeptName2 = tf(130);
        JPanel p2r2 = ip();
        p2r2.add(lbl("department: number=")); p2r2.add(tfDeptNum2); p2r2.add(lbl("name=")); p2r2.add(tfDeptName2);
        addDelRow(rows, p2r2, cbPriceEntry2);

        return bd.outerWrapper;
    }

    private JPanel buildAdditionalSection() {
        BlockData bd = cardBlock("Дополнительно");
        JPanel rows = bd.rows;

        cbWholesaleLevels = cb(); tfWholesaleLevelsMarking = tf(150);
        addRow(rows, cbWholesaleLevels, "wholesale-levels: marking", tfWholesaleLevelsMarking);

        cbMinPriceRestriction = cb();
        tfMprId = tf(185); tfMprSubjectType = tf(60); tfMprSubjectCode = tf(105);
        JPanel m1 = rp(cbMinPriceRestriction, "min-price-restriction:");
        m1.add(lbl("id=")); m1.add(tfMprId); m1.add(lbl("subject-type=")); m1.add(tfMprSubjectType); m1.add(lbl("subject-code=")); m1.add(tfMprSubjectCode);
        addDelRow(rows, m1, cbMinPriceRestriction);

        tfMprType = tf(90); tfMprValue = tf(60);
        JPanel m2 = ip(); m2.add(lbl("type=")); m2.add(tfMprType); m2.add(lbl("value=")); m2.add(tfMprValue);
        addDelRow(rows, m2, cbMinPriceRestriction);

        tfMprSinceDate = tf(155); tfMprTillDate = tf(155); tfMprDeleted = tf(55);
        JPanel m3 = ip();
        m3.add(lbl("since-date=")); m3.add(tfMprSinceDate); m3.add(lbl("till-date=")); m3.add(tfMprTillDate); m3.add(lbl("deleted=")); m3.add(tfMprDeleted);
        addDelRow(rows, m3, cbMinPriceRestriction);

        cbExtraGoods = cb(); tfExtraGoodsMarking = tf(110);
        JPanel eg1 = rp(cbExtraGoods, "extra-goods:"); eg1.add(lbl("marking=")); eg1.add(tfExtraGoodsMarking);
        addDelRow(rows, eg1, cbExtraGoods);

        tfExtraGoodMarking = tf(135); tfExtraGoodBarcode = tf(135); tfExtraGoodQuantity = tf(40);
        JPanel eg2 = ip();
        eg2.add(lbl("good: marking=")); eg2.add(tfExtraGoodMarking);
        eg2.add(lbl("barcode=")); eg2.add(tfExtraGoodBarcode);
        eg2.add(lbl("quantity=")); eg2.add(tfExtraGoodQuantity);
        addDelRow(rows, eg2, cbExtraGoods);

        return bd.outerWrapper;
    }

    // =============================================================
    //  Добавление пользовательских полей в блок
    // =============================================================
    private void addCustomFieldToBlock(BlockData bd) {
        CustomFieldRow cfr = new CustomFieldRow();
        bd.customFields.add(cfr);

        JPanel content = flow(CARD);
        content.add(cfr.checkbox);
        content.add(lbl("тег:"));
        content.add(cfr.nameField);
        content.add(Box.createHorizontalStrut(6));
        content.add(lbl("значение:"));
        content.add(cfr.valueField);

        JPanel wrapper = buildRowWrapper(content, bd.rows);

        FlatButton delBtn = iconBtn("✕", RED, RED_H);
        delBtn.addActionListener(e -> {
            cfr.checkbox.setSelected(false);
            bd.customFields.remove(cfr);
            bd.rows.remove(wrapper);
            bd.rows.revalidate();
            bd.rows.repaint();
        });
        wrapper.add(delBtn, BorderLayout.EAST);

        bd.rows.add(wrapper);
        bd.rows.revalidate();
        bd.rows.repaint();
    }

    // =============================================================
    //  Создание нового пустого блока
    // =============================================================
    private void addNewBlock() {
        BlockData bd = cardBlock("Новый блок");
        blocksPanel.add(bd.outerWrapper);
        blocksPanel.revalidate();
        blocksPanel.repaint();
    }

    // =============================================================
    //  Строки с drag-handle и кнопкой удаления
    // =============================================================
    private void addRow(JPanel rows, JCheckBox cb, String label, JTextField field) {
        JPanel content = rp(cb, label + ":");
        content.add(field);
        addDelRow(rows, content, cb);
    }

    private void addDelRow(JPanel rows, JPanel content, JCheckBox cb) {
        JPanel wrapper = buildRowWrapper(content, rows);

        FlatButton delBtn = iconBtn("✕", RED, RED_H);
        delBtn.addActionListener(e -> {
            if (cb != null) cb.setSelected(false);
            rows.remove(wrapper);
            rows.revalidate();
            rows.repaint();
        });
        wrapper.add(delBtn, BorderLayout.EAST);
        rows.add(wrapper);
    }

    private JPanel buildRowWrapper(JPanel content, JPanel container) {
        JPanel wrapper = new JPanel(new BorderLayout(2, 0));
        wrapper.setBackground(CARD);
        wrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        JPanel handle = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(HANDLE_C);
                int cx = getWidth() / 2 - 4, cy = getHeight() / 2 - 5;
                for (int row = 0; row < 3; row++)
                    for (int col = 0; col < 2; col++)
                        g2.fillOval(cx + col * 5, cy + row * 5, 3, 3);
                g2.dispose();
            }
        };
        handle.setBackground(CARD);
        handle.setPreferredSize(new Dimension(22, 38));
        handle.setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
        handle.setToolTipText("Перетащите для перемещения");

        RowDragger dragger = new RowDragger(wrapper, container);
        handle.addMouseListener(dragger);
        handle.addMouseMotionListener(dragger);

        wrapper.add(handle,  BorderLayout.WEST);
        wrapper.add(content, BorderLayout.CENTER);
        return wrapper;
    }

    // =============================================================
    //  Загрузка дефолтов
    // =============================================================
    private void loadDefaults() {
        tfGoodMarking.setText("555555");       tfName.setText("Алконабор 1");
        tfMarkType.setText("MILK");            tfBarCodeCode.setText("555555");
        tfBarCodeMarked.setText("true");       tfBarCodeCount.setText("1");
        tfBarCodeDefaultCode.setText("true");  tfProductType.setText("ProductSpiritsEntity");
        tfVat.setText("20");                   tfWeight.setText("2504");
        tfGroupId.setText("270401");           tfMeasureTypeId.setText("796");
        tfMeasureTypeName.setText("шт");       tfMeasureTypeRcum.setText("796");
        tfFfdTag.setText("2");                 tfManufacturerId.setText("0000100728");
        tfManufacturerName.setText("ООО \"Бакарди Рус\"");
        tfLocationOnShelf.setText("");         tfErpCode.setText("557953");
        tfChild.setText("false");              tfAgeLimit.setText("");
        tfFullname.setText("Набор марк с экстра гудс");

        tfTraceable.setText("false"); tfDeclared.setText("true"); tfPrecision.setText("1");
        tfExcise.setText("true");     tfBottleVolume.setText("1"); tfBottleCount.setText("1");
        tfBarcodes.setText("5010677925105,8000570004349,4037800111212,8410414004105,5010677925006,7630040404631");
        tfDefaultBarcode.setText("7630040404631");
        tfAlcocodes.setText("0150367000001193680,0150367000002772004,0000000000037181501,0100000061440000041");
        tfBottlePriceBeginDate.setText("2024-03-28"); tfBottlePriceEndDate.setText("2075-12-31"); tfBottlePriceValue.setText("1");

        tfDenyPrint.setText("true");       tfAmountInPackage.setText("1");
        tfAlcoholicContent.setText("15.00"); tfAlcoholicType.setText("462");
        tfVolumeProp.setText("1.000");     tfVetinspection.setText("false");
        tfCheckOnRemains.setText("true");  tfUseByDate.setText("9999");
        tfConsignment.setText("false");    tfAlcocodesEmptyValue.setText("");
        tfCheckForFreeBalance.setText("false");

        tfPrice1.setText("1499.99"); tfCurrency1.setText("RUB");
        tfBeginDate1.setText("2024-04-11T02:00:00"); tfEndDate1.setText("2075-12-31T23:59:59");
        tfNumber1.setText("2"); tfTemplateFormat1.setText("reg_2");
        tfDeptNum1.setText("1"); tfDeptName1.setText("Отдел 1");

        tfPrice2.setText("1578.99"); tfCurrency2.setText("RUB");
        tfBeginDate2.setText("2024-04-11T02:00:00"); tfEndDate2.setText("2075-12-31T23:59:59");
        tfNumber2.setText("1"); tfDeptNum2.setText("1"); tfDeptName2.setText("Отдел 1");

        tfWholesaleLevelsMarking.setText("1231231234"); tfMprId.setText("FIX_MRP||123123123");
        tfMprSubjectType.setText("GOOD"); tfMprSubjectCode.setText("1231231234");
        tfMprType.setText("MIN_PRICE"); tfMprValue.setText("1.00");
        tfMprSinceDate.setText("2000-01-01T00:00:00"); tfMprTillDate.setText("2075-12-31T23:59:59");
        tfMprDeleted.setText("false"); tfExtraGoodsMarking.setText("555555");
        tfExtraGoodMarking.setText("3041094787443"); tfExtraGoodBarcode.setText("3041094787443");
        tfExtraGoodQuantity.setText("1");
    }

    // =============================================================
    //  Генерация XML
    // =============================================================
    private void onGenerateXml() {
        StringBuilder sb = new StringBuilder("<goods-catalog>\n");
        sb.append("  <good");
        if (cbGoodMarking.isSelected()) sb.append(" marking-of-the-good=\"").append(v(tfGoodMarking)).append("\"");
        sb.append(">\n");

        sel(sb, cbName,        "    <name>%s</name>\n",           tfName);
        sel(sb, cbMarkType,    "    <mark-type>%s</mark-type>\n", tfMarkType);
        if (cbBarCode.isSelected()) {
            sb.append("    <bar-code code=\"").append(v(tfBarCodeCode))
              .append("\" marked=\"").append(v(tfBarCodeMarked)).append("\">\n")
              .append("      <count>").append(v(tfBarCodeCount)).append("</count>\n")
              .append("      <default-code>").append(v(tfBarCodeDefaultCode)).append("</default-code>\n")
              .append("    </bar-code>\n");
        }
        sel(sb, cbProductType, "    <product-type>%s</product-type>\n", tfProductType);
        sel(sb, cbVat,         "    <vat>%s</vat>\n",                   tfVat);
        sel(sb, cbWeight,      "    <weight>%s</weight>\n",             tfWeight);
        if (cbGroup.isSelected()) sb.append("    <group id=\"").append(v(tfGroupId)).append("\"/>\n");
        if (cbMeasureType.isSelected()) {
            sb.append("    <measure-type id=\"").append(v(tfMeasureTypeId)).append("\">\n")
              .append("      <name>").append(v(tfMeasureTypeName)).append("</name>\n")
              .append("      <rcum>").append(v(tfMeasureTypeRcum)).append("</rcum>\n")
              .append("    </measure-type>\n");
        }
        sel(sb, cbFfdTag, "    <ffd-tag-1212>%s</ffd-tag-1212>\n", tfFfdTag);
        if (cbManufacturer.isSelected()) {
            sb.append("    <manufacturer id=\"").append(v(tfManufacturerId)).append("\">\n")
              .append("      <name>").append(v(tfManufacturerName)).append("</name>\n")
              .append("    </manufacturer>\n");
        }
        optTag(sb, cbLocationOnShelf, "location-on-shelf", tfLocationOnShelf, "    ");
        sel(sb, cbErpCode, "    <erp-code>%s</erp-code>\n", tfErpCode);
        sel(sb, cbChild,   "    <child>%s</child>\n",       tfChild);
        optTag(sb, cbAgeLimit, "age-limit", tfAgeLimit, "    ");
        sel(sb, cbFullname, "    <fullname>%s</fullname>\n", tfFullname);

        pp(sb, cbTraceable, "traceable", tfTraceable);
        pp(sb, cbDeclared,  "declared",  tfDeclared);
        pp(sb, cbPrecision, "precision", tfPrecision);
        sel(sb, cbExcise, "    <excise>%s</excise>\n", tfExcise);

        if (cbExciseBottles.isSelected()) {
            sb.append("    <excise-bottles>\n")
              .append("      <bottle volume=\"").append(v(tfBottleVolume))
              .append("\" count=\"").append(v(tfBottleCount)).append("\">\n");
            String bcs = v(tfBarcodes), def = v(tfDefaultBarcode);
            if (!bcs.isEmpty()) {
                sb.append("        <barcodes>\n");
                for (String bc : bcs.split(",")) {
                    String t = bc.trim();
                    if (!t.isEmpty()) sb.append("          <barcode").append(t.equals(def) ? " default=\"true\"" : "").append(">").append(t).append("</barcode>\n");
                }
                sb.append("        </barcodes>\n");
            }
            String acs = v(tfAlcocodes);
            if (!acs.isEmpty()) {
                sb.append("        <alcocodes>\n");
                for (String ac : acs.split(",")) { String t = ac.trim(); if (!t.isEmpty()) sb.append("          <alcocode>").append(t).append("</alcocode>\n"); }
                sb.append("        </alcocodes>\n");
            }
            sb.append("        <prices>\n          <price begin-date=\"").append(v(tfBottlePriceBeginDate))
              .append("\" end-date=\"").append(v(tfBottlePriceEndDate)).append("\">").append(v(tfBottlePriceValue))
              .append("</price>\n        </prices>\n      </bottle>\n    </excise-bottles>\n");
        }

        pp(sb, cbDenyPrint,          "deny-print-to-documents",      tfDenyPrint);
        pp(sb, cbAmountInPackage,    "amount-in-package",            tfAmountInPackage);
        pp(sb, cbAlcoholicContent,   "alcoholic-content-percentage", tfAlcoholicContent);
        pp(sb, cbAlcoholicType,      "alcoholic-type",               tfAlcoholicType);
        pp(sb, cbVolumeProp,         "volume",                       tfVolumeProp);
        pp(sb, cbVetinspection,      "vetinspection",                tfVetinspection);
        pp(sb, cbCheckOnRemains,     "check-on-remains",             tfCheckOnRemains);
        pp(sb, cbUseByDate,          "use-by-date",                  tfUseByDate);
        pp(sb, cbConsignment,        "consignment",                  tfConsignment);
        optTag(sb, cbAlcocodesEmpty, "alcocodes", tfAlcocodesEmptyValue, "    ");
        pp(sb, cbCheckForFreeBalance,"check-for-free-balance",       tfCheckForFreeBalance);

        if (cbPriceEntry1.isSelected()) {
            sb.append("    <price-entry price=\"").append(v(tfPrice1)).append("\" currency=\"").append(v(tfCurrency1)).append("\">\n")
              .append("      <begin-date>").append(v(tfBeginDate1)).append("</begin-date>\n")
              .append("      <end-date>").append(v(tfEndDate1)).append("</end-date>\n")
              .append("      <number>").append(v(tfNumber1)).append("</number>\n");
            String fmt = v(tfTemplateFormat1);
            if (!fmt.isEmpty()) sb.append("      <template-format>").append(fmt).append("</template-format>\n");
            sb.append("      <department number=\"").append(v(tfDeptNum1)).append("\">\n")
              .append("        <name>").append(v(tfDeptName1)).append("</name>\n")
              .append("      </department>\n    </price-entry>\n");
        }
        if (cbPriceEntry2.isSelected()) {
            sb.append("    <price-entry price=\"").append(v(tfPrice2)).append("\" currency=\"").append(v(tfCurrency2)).append("\">\n")
              .append("      <begin-date>").append(v(tfBeginDate2)).append("</begin-date>\n")
              .append("      <end-date>").append(v(tfEndDate2)).append("</end-date>\n")
              .append("      <number>").append(v(tfNumber2)).append("</number>\n")
              .append("      <department number=\"").append(v(tfDeptNum2)).append("\">\n")
              .append("        <name>").append(v(tfDeptName2)).append("</name>\n")
              .append("      </department>\n    </price-entry>\n");
        }

        // Пользовательские поля из всех блоков в порядке их отображения
        for (Component comp : blocksPanel.getComponents()) {
            for (BlockData bd : allBlocks) {
                if (bd.outerWrapper != comp) continue;
                for (CustomFieldRow cfr : bd.customFields) {
                    if (!cfr.checkbox.isSelected()) continue;
                    String name = cfr.nameField.getText().trim(); if (name.isEmpty()) continue;
                    String val  = cfr.valueField.getText().trim();
                    if (val.isEmpty()) sb.append("    <").append(name).append("/>\n");
                    else sb.append("    <").append(name).append(">").append(val).append("</").append(name).append(">\n");
                }
                break;
            }
        }

        sb.append("  </good>\n");

        if (cbWholesaleLevels.isSelected())
            sb.append("  <wholesale-levels marking-of-the-good=\"").append(v(tfWholesaleLevelsMarking)).append("\"/>\n");

        if (cbMinPriceRestriction.isSelected()) {
            sb.append("  <min-price-restriction id=\"").append(v(tfMprId))
              .append("\" subject-type=\"").append(v(tfMprSubjectType))
              .append("\" subject-code=\"").append(v(tfMprSubjectCode))
              .append("\" type=\"").append(v(tfMprType))
              .append("\" value=\"").append(v(tfMprValue)).append("\">\n")
              .append("    <since-date>").append(v(tfMprSinceDate)).append("</since-date>\n")
              .append("    <till-date>").append(v(tfMprTillDate)).append("</till-date>\n")
              .append("    <deleted>").append(v(tfMprDeleted)).append("</deleted>\n")
              .append("  </min-price-restriction>\n");
        }
        if (cbExtraGoods.isSelected()) {
            sb.append("  <extra-goods marking-of-the-good=\"").append(v(tfExtraGoodsMarking)).append("\">\n")
              .append("    <good marking-of-the-good=\"").append(v(tfExtraGoodMarking))
              .append("\" barcode=\"").append(v(tfExtraGoodBarcode))
              .append("\" quantity=\"").append(v(tfExtraGoodQuantity)).append("\"/>\n")
              .append("  </extra-goods>\n");
        }
        sb.append("</goods-catalog>");
        xmlResultArea.setText(sb.toString());
        xmlResultArea.setCaretPosition(0);
    }

    private void sel(StringBuilder sb, JCheckBox cb, String fmt, JTextField tf) { if (cb.isSelected()) sb.append(String.format(fmt, v(tf))); }
    private void pp(StringBuilder sb, JCheckBox cb, String key, JTextField tf) {
        if (cb.isSelected()) sb.append("    <plugin-property key=\"").append(key).append("\" value=\"").append(v(tf)).append("\"/>\n");
    }
    private void optTag(StringBuilder sb, JCheckBox cb, String tag, JTextField tf, String indent) {
        if (!cb.isSelected()) return;
        String val = v(tf);
        if (val.isEmpty()) sb.append(indent).append("<").append(tag).append("/>\n");
        else sb.append(indent).append("<").append(tag).append(">").append(val).append("</").append(tag).append(">\n");
    }

    // =============================================================
    //  Конвертация / копирование
    // =============================================================
    private void onCopyXml() {
        String text = xmlResultArea.getText().trim();
        if (text.isEmpty()) { JOptionPane.showMessageDialog(this, "Сначала сгенерируйте XML!", "Ошибка", JOptionPane.WARNING_MESSAGE); return; }
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text), null);
        JOptionPane.showMessageDialog(this, "XML скопирован!", "Готово", JOptionPane.INFORMATION_MESSAGE);
    }
    private void onConvertBase64() {
        String xml = xmlResultArea.getText().trim();
        if (xml.isEmpty()) { JOptionPane.showMessageDialog(this, "Сначала сгенерируйте XML!", "Ошибка", JOptionPane.WARNING_MESSAGE); return; }
        base64ResultArea.setText(Base64.getEncoder().encodeToString(xml.getBytes(StandardCharsets.UTF_8)));
    }
    private void onCopy() {
        String text = base64ResultArea.getText().trim();
        if (text.isEmpty()) { JOptionPane.showMessageDialog(this, "Нет данных!", "Ошибка", JOptionPane.WARNING_MESSAGE); return; }
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text), null);
        JOptionPane.showMessageDialog(this, "Скопировано!", "Готово", JOptionPane.INFORMATION_MESSAGE);
    }

    // =============================================================
    //  UI-утилиты
    // =============================================================
    private String v(JTextField tf) { return tf.getText().trim(); }
    private JCheckBox cb() { JCheckBox c = new JCheckBox(); c.setSelected(true); c.setBackground(CARD); return c; }

    private JTextField tf(int w) {
        JTextField tf = new JTextField();
        tf.setFont(F_NORM);
        tf.setPreferredSize(new Dimension(w, 26));
        tf.setBorder(new CompoundBorder(new LineBorder(BORDER_C, 1, true), new EmptyBorder(2, 6, 2, 6)));
        tf.setBackground(Color.WHITE);
        return tf;
    }

    private JLabel lbl(String t)        { JLabel l = new JLabel(t); l.setFont(F_NORM); l.setForeground(LABEL_C); return l; }
    private JLabel boldLabel(String t)  { JLabel l = new JLabel(t); l.setFont(F_BOLD); l.setForeground(TEXT_C); return l; }
    private JLabel titleLabel(String t) { JLabel l = new JLabel(t); l.setFont(new Font("SansSerif", Font.BOLD, 24)); l.setForeground(TEXT_C); return l; }
    private JLabel sectionLabel(String t){ JLabel l = new JLabel(t); l.setFont(F_BOLD); l.setForeground(TEXT_C); l.setAlignmentX(Component.LEFT_ALIGNMENT); return l; }

    private JPanel flow(Color bg) { JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2)); p.setBackground(bg); return p; }
    private JPanel rp(JCheckBox cb, String label) { JPanel p = flow(CARD); p.add(cb); JLabel l = new JLabel(label); l.setFont(F_BOLD); l.setForeground(TEXT_C); p.add(l); return p; }
    private JPanel ip() { JPanel p = flow(CARD); p.add(Box.createHorizontalStrut(28)); return p; }

    private JPanel centeredRow(JComponent comp) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        p.setBackground(BG); p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, comp.getPreferredSize().height + 6));
        p.add(comp); return p;
    }

    private JPanel leftWrap(JPanel inner, Color bg) {
        JPanel p = new JPanel(new BorderLayout()); p.setBackground(bg);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        p.add(inner, BorderLayout.WEST); return p;
    }

    private Component vgap(int h) { return Box.createVerticalStrut(h); }

    private JTextArea resultArea(boolean wrap) {
        JTextArea a = new JTextArea(); a.setEditable(false); a.setFont(F_MONO);
        a.setBackground(new Color(248, 249, 253)); a.setForeground(TEXT_C);
        a.setLineWrap(wrap); a.setBorder(new EmptyBorder(8, 10, 8, 10)); return a;
    }

    private JScrollPane resultScroll(JTextArea area, int h) {
        JScrollPane sp = new JScrollPane(area);
        sp.setBorder(new LineBorder(BORDER_C, 1, true));
        sp.setPreferredSize(new Dimension(900, h));
        sp.setMaximumSize(new Dimension(Integer.MAX_VALUE, h));
        sp.setMinimumSize(new Dimension(300, h));
        sp.setAlignmentX(Component.LEFT_ALIGNMENT); return sp;
    }

    private JButton flatBtn(String text, Color bg, Color hover, ActionListener action) {
        FlatButton btn = new FlatButton(text, bg, hover); btn.addActionListener(action); return btn;
    }

    private FlatButton iconBtn(String text, Color bg, Color hover) {
        FlatButton b = new FlatButton(text, bg, hover);
        b.setFont(new Font("SansSerif", Font.BOLD, 11));
        b.setPreferredSize(new Dimension(30, 26)); b.setMaximumSize(new Dimension(30, 26)); b.setMinimumSize(new Dimension(30, 26));
        b.setBorder(new EmptyBorder(2, 2, 2, 2)); return b;
    }

    // =============================================================
    //  Внутренние классы
    // =============================================================

    static class BlockData {
        JPanel outerWrapper;
        JPanel rows;
        final List<CustomFieldRow> customFields = new ArrayList<>();
    }

    static class CustomFieldRow {
        final JCheckBox  checkbox   = new JCheckBox();
        final JTextField nameField  = new JTextField(10);
        final JTextField valueField = new JTextField(18);
        CustomFieldRow() {
            checkbox.setSelected(true); checkbox.setBackground(CARD);
            for (JTextField tf : new JTextField[]{nameField, valueField}) {
                tf.setFont(F_NORM);
                tf.setPreferredSize(new Dimension(tf.getPreferredSize().width, 26));
                tf.setBorder(new CompoundBorder(new LineBorder(BORDER_C, 1, true), new EmptyBorder(2, 6, 2, 6)));
                tf.setBackground(Color.WHITE);
            }
        }
    }

    static class RowDragger extends MouseAdapter {
        private final JPanel wrapper;
        private final JPanel container;

        RowDragger(JPanel wrapper, JPanel container) {
            this.wrapper   = wrapper;
            this.container = container;
        }

        @Override public void mousePressed(MouseEvent e)  { wrapper.setBackground(DRAG_BG); repaintChildren(wrapper); }
        @Override public void mouseReleased(MouseEvent e) { wrapper.setBackground(CARD);    repaintChildren(wrapper); }

        @Override
        public void mouseDragged(MouseEvent e) {
            Point p = SwingUtilities.convertPoint(e.getComponent(), e.getPoint(), container);
            Component[] comps = container.getComponents();

            int from = -1;
            for (int i = 0; i < comps.length; i++)
                if (comps[i] == wrapper) { from = i; break; }
            if (from < 0) return;

            int insertBefore = comps.length;
            for (int i = 0; i < comps.length; i++) {
                Rectangle b = comps[i].getBounds();
                if (p.y < b.y + b.height / 2) { insertBefore = i; break; }
            }

            if (insertBefore == from || insertBefore == from + 1) return;

            int to = (insertBefore > from) ? insertBefore - 1 : insertBefore;
            container.remove(wrapper);
            container.add(wrapper, to);
            container.revalidate();
            container.repaint();
        }

        private void repaintChildren(JPanel panel) {
            for (Component c : panel.getComponents()) c.setBackground(panel.getBackground());
        }
    }

    // Drag для блоков: без изменения цвета фона
    static class BlockDragger extends RowDragger {
        BlockDragger(JPanel wrapper, JPanel container) { super(wrapper, container); }
        @Override public void mousePressed(MouseEvent e)  {}
        @Override public void mouseReleased(MouseEvent e) {}
    }

    static class FlatButton extends JButton {
        private final Color base, hover;
        private boolean hot = false;
        FlatButton(String text, Color base, Color hover) {
            super(text); this.base = base; this.hover = hover;
            setUI(new BasicButtonUI());
            setContentAreaFilled(false); setFocusPainted(false); setBorderPainted(false); setOpaque(false);
            setForeground(Color.WHITE);
            setFont(new Font("SansSerif", Font.BOLD, 13));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(7, 18, 7, 18));
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hot = true;  repaint(); }
                public void mouseExited (MouseEvent e) { hot = false; repaint(); }
            });
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(hot ? hover : base);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
            g2.setFont(getFont()); g2.setColor(getForeground());
            FontMetrics fm = g2.getFontMetrics();
            Rectangle2D r = fm.getStringBounds(getText(), g2);
            g2.drawString(getText(), (int)((getWidth()-r.getWidth())/2), (int)((getHeight()-r.getHeight())/2)+fm.getAscent());
            g2.dispose();
        }
    }
}
