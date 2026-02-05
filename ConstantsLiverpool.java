/*     */ package com.synthesis.bridge.liverpool.bcore.business;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.entities.requests.FieldRequest;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import java.util.regex.Pattern;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public interface ConstantsLiverpool
/*     */ {
/*     */   public static final String CASA = "CASA";
/*     */   public static final String PAGUE_HASTA = "PAGUE HASTA";
/*     */   public static final String PAGOS_FIJOS = "PAGOS FIJOS";
/*     */   public static final String PRESUPUESTO_DIFERIDO = "PRESUPUESTO DIFERIDO";
/*     */   public static final String PAGUE_EN = "PAGUE EN";
/*     */   public static final String DILISA = "DILISA";
/*     */   public static final String EXTERNAS = "EXTERNAS PARTICIPANTES";
/*     */   public static final String DIFERIDO = "Diferido";
/*     */   public static final int BANK_CODE_EXTERNA = 0;
/*     */   public static final String TYPE_CODE_LPC = "LPC";
/*     */   public static final String TYPE_CODE_EXT = "Ext";
/*     */   public static final int CARD_LENGTH = 16;
/*     */   public static final int PREFIX_IDENTIFIER = 1;
/*     */   public static final String ITEM_ELECTRONIC_GIFT = "790000000001";
/*     */   public static final String PREF_ITEM_ELECTRONIC_GIFT = "79";
/*     */   public static final String PREFIX_MONEDERO_ROBUSTECIDO = "8";
/*     */   public static final String PREFIX_MONEDERO_CORP1 = "812";
/*     */   public static final String PREFIX_MONEDERO_CORP2 = "820";
/*     */   public static final String DEPARTMENT_ITEM_ELECTRONIC_GIFT = "999";
/*     */   public static final String PRESUPUESTO_PLAN_ID = "200";
/*  37 */   public static final DecimalNumber MAX_QTY_MGNTD_ALLOWED = new DecimalNumber(500);
/*  38 */   public static final DecimalNumber GIFT_ITEM_PRICE = new DecimalNumber("0.01");
/*  39 */   public static final DecimalNumber GIFT_ITEM_PRICE_SBB = new DecimalNumber("1.00");
/*     */   
/*     */   public static final String ITEM_TAX_PERCENTAGE_TYPE = "Percentage";
/*     */   
/*  43 */   public static final String TYPE_DECIMAL_LIVERPOOL = FieldRequest.TYPE_DECIMAL(6, 2);
/*     */ 
/*     */   
/*     */   public static final String CP_DEFAULT = "00000";
/*     */ 
/*     */   
/*     */   public static final String FESTEJADO_DEFAULT = "Festejado ";
/*     */ 
/*     */   
/*     */   public static final String DATE_FORMAT_MESA_MES = "yyyy-MM-dd HH:MM:ss";
/*     */   
/*     */   public static final String AUTOMATIC_DISCOUNT = "AutomaticDiscount";
/*     */   
/*     */   public static final String DISCOUNT_ATG = "discountATG";
/*     */   
/*     */   public static final int AMOUNT_INT_DIGITS = 10;
/*     */   
/*     */   public static final int AMOUNT_DEC_DIGITS = 2;
/*     */   
/*  62 */   public static final Pattern AMOUNT_PATTERN_0 = Pattern.compile("\\d{1,10}|\\d{1,10}\\.\\d{0,2}");
/*     */   public static final String SEPARATOR = ":";
/*     */   public static final String MESSAGE_CONFIRM_TRANSACTION_SUSPENDED = "Transaccón exitosa";
/*     */   public static final String TRADE_IN_PRINTER_MESSAGE = "label.promo.printer.message";
/*     */   public static final String REFUND_OMS = "${omsRefund}";
/*     */   public static final String NUEVO = "nuevo";
/*     */   public static final String AGREGAR = "agregar";
/*     */   public static final String ENVIAR = "enviar";
/*     */   public static final String IMPRIMIR = "imprimir";
/*     */   public static final String NO = "NO";
/*     */   public static final String GET_DOWNLOADABLE_CODE = "${getDownloadableCode}";
/*     */   public static final String ESTIMATED_DELIVERY_DATE_OMS = "${msgEstimatedDeliveryDate}";
/*     */   public static final String ORDER_LOAD_OMS = "${msgOrderLoad}";
/*     */   public static final String GET_ORDER_DETAIL_OMS = "${msgGetOrderDetail}";
/*     */   public static final String REFOUND_CONFIRMATION_OMS = "${msgRefoundConfirmation}";
/*     */   public static final String ORDER_CANCELATION_OMS = "${msgOrderCancelation}";
/*     */   public static final String REFUND_CONFIRMATION_SOFT_LINE = "${msgRefundConfirmationSoftLine}";
/*     */   public static final String ORDER_LOAD_BT = "${requestOrderLoadBT}";
/*     */   
/*     */   public static interface ExceptionListTypes {
/*     */     public static final String WARRANTY = "warrantyList";
/*     */     public static final String INVOICE_CONFIRMATION = "invoiceConfirmation";
/*     */     public static final String VARIANTE = "varianteList";
/*     */     public static final String INSURANCE = "insuranceList";
/*     */     public static final String CHECKBOXMKP = "checkBoxMkp";
/*     */     public static final String COMBOBOX = "comboBox"; }
/*     */   
/*     */   public static interface TipoMesaRegalo {
/*     */     public static final String NORMAL = "0";
/*     */     public static final String PAQUETERIA = "1";
/*     */     public static final String CERTIFICADO_ELECTRONICO = "2";
/*     */     public static final String EXPERIENCIAS = "3";
/*     */     public static final String ORDEN_VENTA = "4";
/*     */     public static final String VENTA_OMNICANAL = "5"; }
/*     */   
/*     */   public static interface TiposRegaloElectronico {
/*     */     public static final int REGALO_ABIERTO = 1;
/*     */     public static final int JUEGO_ABIERTO = 2;
/*     */     public static final int CERTIFICADO_DE_REGALO_CON_PRECIO_FIJO = 3;
/*     */     public static final int CERTIFICADO_DE_REGALO_CON_PRECIO_ABIERTO = 4; }
/*     */   
/*     */   public static interface FunctionParamNameLiverpool {
/*     */     public static final String PINPAD_RESPONSE_EMV_TAGS = "PINPAD_RESPONSE_EMV_TAGS";
/*     */     public static final String PINPAD_RESPONSE_TOKENS = "PINPAD_RESPONSE_TOKENS"; }
/*     */   
/*     */   public static interface Data {
/*     */     public static final String MONEDERO = "MONEDERO";
/*     */     public static final String VALE = "VALE"; }
/*     */   
/*     */   public static interface Vale {
/*     */     public static final String IS_VALE_PAYMENT = "isValePayment";
/*     */     public static final String VALE_VUELTO = "valeVuelto";
/*     */   }
/*     */   
/*     */   public static interface InputType {
/*     */     public static final String CANAL_MOVIL = "CANAL_MOVIL";
/*     */   }
/*     */   
/*     */   public static interface Alimentos {
/*     */     public static final String COMANDA_DESAYUNO_EMPLE = "1000000";
/*     */     public static final String PROPINA_CODE = "2000000000000009999990";
/*     */     public static final String STATUS_COMANDA_FILE_PAID = "S";
/*     */     public static final String STATUS_COMANDA_FILE_ANUL = "A";
/* 125 */     public static final Integer ONLINE = new Integer(1);
/* 126 */     public static final Integer OFFLINE = new Integer(0);
/*     */   }
/*     */   
/*     */   public static interface AuthorizationType
/*     */   {
/*     */     public static final String ONLINE = "ONLINE";
/*     */     public static final String APROBACION_TELEFONICA = "APROBACION TELEFONICA";
/*     */     public static final String APROBACION_POR_LIMITE = "APROBACION POR LIMITE";
/*     */     public static final String APROBACION_DEV_OFFLINE_LIMITE = "APROBACION_DEV_OFFLINE_LIMITE";
/*     */   }
/*     */   
/*     */   public static interface Retiro
/*     */   {
/*     */     public static final String STATUS_WITHDRAWAL_CONFIRMADO = "C";
/*     */     public static final String STATUS_WITHDRAWAL_PENDIENTE = "P";
/*     */   }
/*     */   
/*     */   public static interface PinpadConstant
/*     */   {
/* 145 */     public static final Integer PINPAD_BAND = new Integer(1);
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 150 */     public static final Integer SMART_CHIP = new Integer(2);
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 156 */     public static final Integer FALLBACK_BAND = new Integer(3);
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 161 */     public static final Integer PINPAD_MANUAL = new Integer(4);
/*     */     
/* 163 */     public static final Integer CONTACTLESS = new Integer(5);
/*     */     
/* 165 */     public static final Integer MSR_CONTACTLESS = new Integer(6);
/*     */   }
/*     */ 
/*     */   
/*     */   public static interface HipotecaVerde
/*     */   {
/*     */     public static final String HIPOTECA_VERDE_WALLET_VIRTUAL = "hipoteca.verde.walletVirtual";
/*     */     
/*     */     public static final String HIPOTECA_VERDE_CERTIFICATE = "hipoteca.verde.certificate";
/*     */   }
/*     */ 
/*     */   
/*     */   public static interface PromoConstants
/*     */   {
/*     */     public static final String PROMO_EVENT_SET = "event";
/*     */     
/*     */     public static final String PROMO_COUPON_SET = "coupon";
/*     */     public static final String PROMO_ATTRIBUTE_ID = "id";
/*     */     public static final String BENEFIT_PRINTER_MESSAGE = "printerMessage";
/*     */     public static final String BENEFIT_DISPLAY_MESSAGE = "displayMessage";
/*     */     public static final String BENEFIT_TLOG_MESSAGE = "TLOGMessage";
/*     */     public static final String BENEFIT_ACCOUNT = "account";
/*     */     public static final String BENEFIT_BASE_AMOUNT = "baseAmount";
/*     */     public static final String BENEFIT_TLOG_MESSAGE_CRM3 = "tlogMessageCRM3";
/*     */     public static final String PAYMENT_PLAN_INSTALLMENTS = "installments";
/*     */     public static final String PAYMENT_PLAN_ID = "planId";
/*     */     public static final String PAYMENT_PLAN_NAME = "planName";
/*     */     public static final String PAYMENT_PLAN_BANK = "bank";
/*     */     public static final String PAYMENT_PLAN_MIN_LIMIT = "minLimit";
/*     */     public static final String PAYMENT_PLAN_TENDER = "tender";
/*     */     public static final String PAYMENT_PLAN_PREFIXES = "prefix";
/*     */     public static final String PAYMENT_PLAN_EXCLUDED_PREFIXES = "excludedPrefix";
/*     */     public static final String TENTATIVE_PREFIX = "prefix";
/*     */     public static final String TENTATIVE_EXCLUDED_PREFIXES = "excludedPrefix";
/*     */     public static final String TENTATIVE_MIN_PERCENT = "minPercent";
/*     */     public static final String TENTATIVE_PLAN_ID = "paymentplanid";
/*     */     public static final String TENTATIVE_TENDER = "tender";
/*     */     public static final String TENTATIVE_INSTALLMENTS = "installments";
/*     */     public static final String APPLY_LINE_XPRICE = "xprice";
/*     */     public static final String PROMO_LOYALTY_BENEFIT = "LoyaltyBenefit";
/*     */     public static final String PROMO_FACTOR_LOYALTY_BENEFIT = "FactorLoyaltyBenefit";
/*     */     public static final String PROMO_TENTATIVE_BENEFIT = "TentativeBenefit";
/*     */     public static final String PROMO_LEALTAD = "LEALTAD";
/*     */     public static final String FIRST_DAY_DISCOUNT_FACTOR = "firstDayDiscountFactor";
/*     */     public static final String OPENING_DISCOUNT_DESCRIPTOR = "openingDiscountDescriptor";
/*     */     public static final String FIRST_DAY_REASON_CODE = "firstDayPayment";
/*     */     public static final String DISCOUNT_PERCENTAGE = "discountPercentage";
/*     */     public static final String DISCOUNT_AMOUNT = "discountAmount";
/*     */     public static final String UNIT_DISCOUNT_AMOUNT = "unitDiscountAmount";
/*     */     public static final String NEW_PRICE = "newPrice";
/*     */     public static final String FACTOR = "factor";
/*     */     public static final String LOYALTY_VALUE = "value";
/*     */     public static final String MONEDERO_TYPE = "Monedero";
/*     */     public static final String PROMO_SINGLE = "PROMO_SINGLE";
/*     */     public static final String BENEFIT_TYPE_PAYMENT_PLAN = "PaymentPlanBenefit";
/*     */     public static final String BENEFIT_TYPE_PERCENTAGE_DISCOUNT = "PercentageDiscount";
/*     */     public static final String BENEFIT_TYPE_FIXED_DISCOUNT = "FixedDiscount";
/*     */     public static final String BENEFIT_TYPE_NEW_PRICE = "NewPrice";
/*     */     public static final String BENEFIT_TYPE_COUPON = "CouponBenefit";
/*     */     public static final String LABEL_LIST_PROMO = "label.list.promo";
/*     */   }
/*     */   
/*     */   public static interface TransactionStatusPromo
/*     */   {
/*     */     public static final String INITRX = "INITRX";
/*     */     public static final String FIND_ITEM = "FINDITEM";
/*     */   }
/*     */   
/*     */   public static interface EventPromo
/*     */   {
/*     */     public static final String PROMO_NEXTOFFER_ITEM = "NEXTOFFER-ITEM";
/*     */     public static final String PROMO_NEXTOFFER_DILISA = "NEXTOFFER-DILISA";
/*     */     public static final String PROMO_TRX = "TRX";
/*     */     public static final String PROMO_NEXTOFFER_CRM_SIEBEL = "NEXTOFFER-CRM-SIEBEL";
/*     */     public static final String PROMO_NEXTOFFER_CRM_LOYALTY = "NEXTOFFER-CRM-LOYALTY";
/*     */     public static final String EVENT = "event";
/*     */   }
/*     */   
/*     */   public static interface AccountType
/*     */   {
/* 245 */     public static final Integer DILISA = new Integer(1);
/* 246 */     public static final Integer LPC = new Integer(2);
/* 247 */     public static final Integer MONEDERO_ELECTRONICO = new Integer(3);
/* 248 */     public static final Integer VALE = new Integer(4);
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public static interface AccountTypeMonedero
/*     */   {
/* 259 */     public static final Integer MONEDERO_VIRTUAL = new Integer(0);
/* 260 */     public static final Integer MONEDERO_ELECTRONICO_MSR = new Integer(1);
/* 261 */     public static final Integer MONEDERO_LPC = new Integer(2);
/* 262 */     public static final Integer MONEDERO_DILISA = new Integer(3);
/* 263 */     public static final Integer MONEDERO_ESPECIAL = new Integer(4);
/*     */   }
/*     */ 
/*     */   
/*     */   public static interface InvoiceTypes
/*     */   {
/*     */     public static final String NORMAL_INVOICE = "Normal";
/*     */     
/*     */     public static final String FOREIGN_INVOICE = "Extranjero";
/*     */     
/*     */     public static final String GENERIC_INVOICE = "Generico";
/*     */     public static final String SEARCH_CLIENT_DATA_INVOICE = "Buscar";
/*     */     public static final String FISICA_MORAL = "Fisica/Moral";
/*     */     public static final String ACREDITAR_PROPIEDAD = "Acreditar propiedad";
/* 277 */     public static final Integer NORMAL_INVOICE_CODE = new Integer(0);
/* 278 */     public static final Integer FOREIGN_INVOICE_CODE = new Integer(1);
/* 279 */     public static final Integer GENERIC_INVOICE_CODE = new Integer(2);
/* 280 */     public static final Integer SEARCH_CLIENT_DATA_INVOICE_CODE = new Integer(3);
/*     */   }
/*     */   
/*     */   public static interface InvoiceTypesV4
/*     */   {
/*     */     public static final String PERSONA_FISICA = "Persona Física";
/*     */     public static final String PERSONA_MORAL = "Persona Moral";
/*     */     public static final String GENERIC_INVOICE = "Genérico";
/*     */     public static final String FOREIGN_INVOICE = "Extranjero";
/* 289 */     public static final Integer FISICA_INVOICE_CODE = new Integer(0);
/* 290 */     public static final Integer MORAL_INVOICE_CODE = new Integer(1);
/* 291 */     public static final Integer GENERIC_INVOICE_CODE = new Integer(2);
/* 292 */     public static final Integer FOREIGN_INVOICE_CODE = new Integer(3);
/* 293 */     public static final Integer SEARCH_CLIENT_DATA_INVOICE_CODE = new Integer(4);
/*     */     
/* 295 */     public static final Integer RFC_FISICA_LENGTH = new Integer(13);
/* 296 */     public static final Integer RFC_MORAL_LENGTH = new Integer(12);
/*     */   }
/*     */   
/*     */   public static interface InvoiceGenericTypes
/*     */   {
/*     */     public static final String GENERIC_TAX_REGIMEN_CODE = "616";
/*     */     public static final String GENERIC_TAX_REGIMEN_DESC = "Sin obligaciones fiscales";
/*     */     public static final String GENERIC_USO_CFDI_CODE = "S01";
/*     */     public static final String GENERIC_USO_CFDI_DESC = "Sin efectos fiscales";
/*     */     public static final String FOREIGN_INVOICE_RFC = "XEXX010101000";
/*     */     public static final String GENERIC_INVOICE_RFC = "XAXX010101000";
/*     */   }
/*     */   
/*     */   public static interface TerminalReportTypes
/*     */   {
/*     */     public static final String APERTURA_TERMINAL = "APERTURA";
/*     */     public static final String CARGA_TERMINAL = "CARGA";
/*     */     public static final String SOLICITUD_USUARIO = "SOLICITUD";
/*     */   }
/*     */   
/*     */   public static interface TLOGConstants
/*     */   {
/*     */     public static final String NOT_SENT_DIRECTORY = "notSent";
/*     */     public static final String FILE_SEPARATOR = "/";
/*     */   }
/*     */   
/*     */   public static interface TarjEventMesa
/*     */   {
/*     */     public static final String EVENT_1 = "000091";
/*     */     public static final String EVENT_2 = "000098";
/*     */   }
/*     */   
/*     */   public static interface Sastreria
/*     */   {
/*     */     public static final String FOLIO = "sastreria.print.folio";
/*     */     public static final String SKU_1 = "sastreria.sku.response.one";
/*     */     public static final String SKU_2 = "sastreria.sku.response.two";
/*     */   }
/*     */   
/*     */   public static interface WarningMessages
/*     */   {
/*     */     public static final String HAS_SUGGESTED_PROMOTION = "warning.hasSuggestePromotion";
/*     */     public static final String EXCEED_LIMIT = "warning.exceedLimite";
/*     */     public static final String CLIENTE_CONSENTIDO = "warning.especialCustomer";
/*     */     public static final String INVALID_TICKET_FOR_INVOICE = "warning.invalidTicketForInvoice";
/*     */     public static final String CRM_COUPON_INGRESADO = "liverpool.crm.cupon.correcto.ingresado";
/*     */     public static final String SASTRERIA_EIC_DOWN = "warning.sastreria.eic.down";
/*     */     public static final String CHECK_USED = "warning.used.check";
/*     */     public static final String UPDATE_EMPLOYEE_PASSWORD_SUCCESS = "warning.employee.update.password.success";
/*     */     public static final String NOTICE_ANTIMONEY_LAUNDRY_ITEMS_SECTION = "warning.antimoneylaundry.items.section";
/*     */     public static final String NOTICE_ANTIMONEY_LAUNDRY_MAX_CASH = "warning.antimoneylaundry.max.cash";
/*     */     public static final String NOTICE_TIEMPO_AIRE = "warning.tiempoaire";
/*     */     public static final String WARNING_TITLE = "warning.employee.update.password.title";
/*     */     public static final String TERMINAL_CLOSED_MESSAGE = "warning.terminalClose.message";
/*     */     public static final String TERMINAL_CLOSED_TITLE = "warning.terminalClose.title";
/*     */     public static final String EIC_CONNECTION_FAILURE = "warning.eic.connection.failure";
/*     */     public static final String INVALID_BILLING_FILE = "warning.invalid.billing.file";
/*     */     public static final String CICS_DIDNT_RECEIVE_MESSAGE = "error.CICS_DIDNT_RECEIVE_MESSAGE";
/*     */     public static final String ERROR_PROMO = "error.ERROR_PROMO";
/*     */     public static final String INVOICE_SUCCESS = "warning.aviso.invoice.success";
/*     */     public static final String FINISH_TRAINING_MODE = "warning.finishTrainingMode";
/*     */     public static final String NOTICE_CLICK_COLLECT = "warning.clickCollect";
/*     */     public static final String NOTICE_SEND_ADDRESS = "warning.sendAddress";
/*     */     public static final String MARKETPLACE_NOTICE_CLIENT = "warning.marketplace.noticeClient";
/*     */     public static final String WARNING_PAGO_CODI = "warning.invalid.cancel.codi";
/*     */     public static final String WARNING_VIRTUAL_TICKET_SENT = "warning.dev.cdp.virtualTicketSent";
/*     */     public static final String WARNING_REFUND_MESA_REGALOS = "warning.refund.mesaRegalos";
/*     */     public static final String WARNING_REFUND_MESA_REGALOS_OMS = "warning.refund.oms.mesaRegalos";
/*     */     public static final String PAYMENT_AMOUNT_CREDIT_INFONAVIT = "warning.payment.amount.credit.infonavit";
/*     */     public static final String INVOICE_CONFIRMATION_DATA = "warning.data.invoice";
/*     */     public static final String WARNING_TELEPHONE_OPERATOR = "warning.telephone.operator";
/*     */     public static final String WARNING_SALES_CONFIGURATION = "warning.sales.configuration";
/*     */     public static final String WARNING_ITEMS_NOT_ALLOWED = "warning.items.not.allowed.alimentos";
/*     */     public static final String NOTICE_SEND_ADDRESS_MESA = "warning.sendAddress.mesa";
/*     */     public static final String WARNING_AVISO_CLIENTE_TRAJO_ITEMS = "warning.aviso.cliente.trajo.items";
/*     */   }
/*     */   
/*     */   public static interface InputTypeConstants
/*     */   {
/*     */     public static final String TECLEADA = "T";
/*     */     public static final String ESCANEADA = "E";
/*     */     public static final String DESLIZADA = "D";
/*     */     public static final String INSERTADA = "I";
/*     */   }
/*     */   
/*     */   public static interface ResponseMessageCode
/*     */   {
/*     */     public static final String CODE_SIN_SISTEMA = "28";
/*     */     public static final String CODE_SIN_CICS = "29";
/*     */   }
/*     */   
/*     */   public static interface PrinterTemplate
/*     */   {
/*     */     public static final String TEMPLATE_PUNTOS_BANCOMER = "puntosBmer.vcl";
/*     */     public static final String TEMPLATE_TRANSACTION = "transaction.vcl";
/*     */     public static final String TEMPLATE_TRAINING = "training.vcl";
/*     */     public static final String TEMPLATE_BALANCE = "balance.vcl";
/*     */     public static final String TEMPLATE_RELOJES = "presupuestoRelojesList.vcl";
/*     */     public static final String TEMPLATE_BUDGET = "budget.vcl";
/*     */     public static final String TEMPLATE_TERMINAL_REPORT = "terminalReport.vcl";
/*     */     public static final String TEMPLATE_CHECK = "check.vcl";
/*     */   }
/*     */   
/*     */   public static interface OperationStep
/*     */   {
/*     */     public static final String CARD_PAYMENT_TELEPHONIC = "cardPaymentTelephonic";
/*     */     public static final String CARD_PAYMENT_CONFIRM = "cardPaymentConfirm";
/*     */     public static final String CARD_PAYMENT_CANCEL_EGLOBAL = "cardPaymentCancelEglobal";
/*     */     public static final String CARD_PAYMENT_PIN_BLOCK = "cardPaymentPinBlock";
/*     */   }
/*     */   
/*     */   public static interface ErrorMessages
/*     */   {
/*     */     public static final String PINPAD_AUTO_RECHAZADA = "pinpad.error.C54.1";
/*     */     public static final String PINPAD_REMOVIDA = "pinpad.error.C54.2";
/*     */     public static final String PINPAD_NO_KEYS = "pinpad.error.C54.3";
/*     */     public static final String PINPAD_RETIRAR_TARJETA = "pinpad.error.C54.5";
/*     */     public static final String ERROR_NOT_SALES_IMPORTATION = "error.ERROR_NOT_SALES_IMPORTATION";
/*     */   }
/*     */   
/*     */   public static interface TipoCentroDiseno
/*     */   {
/*     */     public static final String NORMAL = "0";
/*     */     public static final String PAQUETERIA = "1";
/*     */   }
/*     */   
/*     */   public static interface SaleConstants
/*     */   {
/*     */     public static final String PROMOS_TO_SHOW = "promosToShow";
/*     */     public static final String SUGGESTION_TO_SHOW = "suggestionToShow";
/*     */     public static final String SUGGESTION_HV_TO_SHOW = "suggestionHVToShow";
/*     */   }
/*     */   
/*     */   public static interface ChequePayment
/*     */   {
/*     */     public static final String SI_FRANQUEA = "10";
/*     */     public static final String NO_FRANQUEA = "00";
/*     */     public static final String WRITE_TYPE_PRINTER = "10";
/*     */     public static final String WRITE_TYPE_MANUAL = "00";
/*     */   }
/*     */   
/*     */   public static interface TerminalReport
/*     */   {
/*     */     public static final String APPLICATION_NAME_POS = "BPOS";
/*     */   }
/*     */   
/*     */   public static interface PrinterInformation
/*     */   {
/*     */     public static final String PRINTER_TYPE_POS_4610 = "1001";
/*     */   }
/*     */   
/*     */   public static interface SizeBytes {
/*     */     public static final String KB = "KB";
/*     */     public static final String MB = "MB";
/*     */     public static final String GB = "GB";
/*     */   }
/*     */   
/*     */   public static interface MultipleType {
/*     */     public static final String MULTIPLE = "multiple";
/*     */     public static final String DOBLE = "doble";
/*     */     public static final String CORRESPONSALIA = "corresponsalia";
/*     */     public static final String INVOICE = "invoice";
/*     */     public static final String CLIENTE = "cliente";
/*     */     public static final String DIRECCION_CLIENTE1 = "direccionCliente1";
/*     */     public static final String DIRECCION_CLIENTE2 = "direccionCliente2";
/*     */     public static final String WARRANTY_DATA = "warrantyData";
/*     */     public static final String FOREIGN_INVOICE = "foreignInvoice";
/*     */     public static final String GENERIC_INVOICE = "genericInvoice";
/*     */     public static final String SEARCH_DATA_CLIENT_INVOICE = "searchDataClientInvoice";
/*     */     public static final String ADD_CUSTOMER = "addCustomer";
/*     */     public static final String UPDATE_CUSTOMER = "updateCustomer";
/*     */     public static final String REQUEST_APPLE_EMAIL = "requestAppleEmail";
/*     */     public static final String FORM_SAMSUNG_CARE = "formSamsungCare";
/*     */   }
/*     */   
/*     */   public static interface ChoiceType {
/* 472 */     public static final Integer TYPE_FINISH_CONFIRM = new Integer(1);
/* 473 */     public static final Integer TYPE_INVOICE_CONFIRM = new Integer(2);
/* 474 */     public static final Integer TYPE_NO_SUGGESTED = new Integer(3);
/* 475 */     public static final Integer CHOICE_BUTTON = new Integer(4);
/* 476 */     public static final Integer TYPE_INPUT_CHOICE = new Integer(5);
/* 477 */     public static final Integer TYPE_PINPAD_CHOICE = new Integer(6);
/*     */   }
/*     */ 
/*     */   
/*     */   public static interface WarrningType
/*     */   {
/*     */     public static final int WARNING_MESSAGE = 1;
/*     */     
/*     */     public static final int ADDITIONAL_DATA_MESSAGE = 2;
/*     */     
/*     */     public static final int ADDITIONAL_DATA_MESSAGE_LINUX = 3;
/*     */   }
/*     */ 
/*     */   
/*     */   public static interface ServiceTitles
/*     */   {
/*     */     public static final String CONSULTING = "0";
/*     */     
/*     */     public static final String BUDGET = "3";
/*     */     public static final String BROWSER_SERVICES = "4";
/*     */   }
/*     */   
/*     */   public static interface StoreDescription
/*     */   {
/*     */     public static final String DEFAULT_STORE_DESCRIPTOR = "liverpool";
/*     */     public static final String TYPE_TH = ":TH:";
/*     */     public static final String TYPE_TH2 = ":TH2:";
/*     */     public static final String PRINTING_TYPE_TH = "TH";
/*     */     public static final String PRINTING_TYPE_TH2 = "TH2";
/*     */     public static final String PRINTING_TYPE_N = "N";
/*     */   }
/*     */   
/*     */   public static interface Coupons
/*     */   {
/*     */     public static final String OTHER_COUPON = "1";
/*     */     public static final String GENERAL_COUPON = "coupon.generalCoupon.description";
/*     */     public static final String BRIGHT_STAR_COUPON = "coupon.brightStarCoupon.description";
/*     */     public static final String PROMASS_COUPON = "coupon.promassCoupon.description";
/*     */   }
/*     */   
/*     */   public static interface Pocket
/*     */   {
/*     */     public static final String TYPE_CARD = "0";
/*     */     public static final String TYPE_LOYALTY = "1";
/*     */     public static final String POCKET_CARD = "ewallet.card.description";
/*     */     public static final String POCKET_LOYALTY = "ewallet.loyalty.description";
/*     */   }
/*     */   
/*     */   public static interface DinamicCoupons
/*     */   {
/*     */     public static final String ENCABEZADO_LABEL = "encabezado";
/*     */     public static final String BENEFICIO_LABEL = "beneficio";
/*     */     public static final String DESC_BENEFICIO_LABEL = "descBeneficio";
/*     */     public static final String COND_PROMO_LABEL = "condPromo";
/*     */     public static final String TYPE_FONT_F1 = "@@f1";
/*     */     public static final String TYPE_FONT_F2 = "@@f2";
/*     */     public static final String TYPE_FONT_F3 = "@@f3";
/*     */     public static final String TYPE_FONT_F4 = "@@f4";
/*     */     public static final String TYPE_FONT_F5 = "@@f5";
/*     */     public static final String TYPE_FONT_F6 = "@@f6";
/*     */     public static final String TYPE_FONT_F7 = "@@f7";
/*     */     public static final String TYPE_FONT_F8 = "@@f8";
/*     */     public static final String TYPE_FONT_F9 = "@@f9";
/*     */     public static final String TYPE_FONT_F10 = "@@f10";
/*     */     public static final String TYPE_FONT_F11 = "@@f11";
/*     */     public static final String TYPE_FONT_BOLD = "@@b";
/*     */     public static final String TYPE_FONT_UNDERLINE = "@@u";
/*     */     public static final String TYPE_FONT_SCALE = "@@t";
/*     */     public static final String TYPE_FONT_NORMAL = "@@n";
/*     */     public static final int SET_FONT_A = 0;
/*     */     public static final int SET_FONT_B = 1;
/*     */     public static final int SET_FONT_A_DH = 16;
/*     */     public static final int SET_FONT_B_DH = 17;
/*     */     public static final int SET_FONT_A_DW = 32;
/*     */     public static final int SET_FONT_B_DW = 33;
/*     */     public static final int SET_FONT_A_DHDW = 48;
/*     */     public static final int SET_FONT_B_DHDW = 49;
/*     */     public static final int SELECT_12_CPI = 5;
/*     */     public static final int SELECT_15_CPI = 3;
/*     */     public static final int SELECT_17_CPI = 2;
/*     */   }
/*     */   
/*     */   public static interface MesaRegalosMESRequest
/*     */   {
/*     */     public static final String REPLACE_EVENT_NUMBER = "${numeroEvento}";
/*     */     public static final String ERROR_CODE = "errorCode";
/*     */     public static final String REPLACE_CONFIRMA = "${confirma}";
/*     */     public static final String REPLACE_CANCELA = "${cancelaMES}";
/*     */   }
/*     */   
/*     */   public static interface MesaRegalosActionType
/*     */   {
/* 569 */     public static final Integer VENTA = new Integer(0);
/* 570 */     public static final Integer DEVOLUCION = new Integer(1);
/* 571 */     public static final Integer CANCELACION = new Integer(2);
/*     */   }
/*     */   
/*     */   public static interface ItemProductType {
/* 575 */     public static final Integer SL = new Integer(0);
/* 576 */     public static final Integer BT = new Integer(1);
/* 577 */     public static final Integer EXPERIENCE = new Integer(2);
/* 578 */     public static final Integer ELECTRONIC = new Integer(3);
/* 579 */     public static final Integer GIFT_CERTIFICATE = new Integer(4);
/*     */   }
/*     */   
/*     */   public static interface EICResponseType
/*     */   {
/*     */     public static final String ERROR_DE_SISTEMA = "ERROR DE SISTEMA";
/*     */     public static final String TIEMPO_DE_ESPERA_AGOTADO = "TIEMPO DE ESPERA AGOTADO";
/*     */     public static final String ERROR_DE_CONEXION = "ERROR DE CONEXION";
/*     */   }
/*     */   
/*     */   public static interface TipoVentaMarketPlace {
/*     */     public static final String SOFT_LINE = "0";
/*     */     public static final String BIG_TICKET = "1";
/*     */   }
/*     */   
/*     */   public static interface MaskExternalCard {
/*     */     public static final int CARD_EXTERNAL_PREFIX_DIGITS = 8;
/*     */     public static final int CARD_EXTERNAL_SUFIX_DIGITS = 4;
/*     */     public static final String CARD_EXTERNAL_CHARACTER = "0";
/*     */   }
/*     */   
/*     */   public static interface BrowserServicesIDs {
/* 601 */     public static final Integer EMPLOYEES_WEB_SERVICE_ID = new Integer(100);
/* 602 */     public static final Integer CUSTOMERS_WEB_SERVICE_ID = new Integer(101);
/* 603 */     public static final Integer TRANFER_STATUS_WEB_SERVICE_ID = new Integer(102);
/* 604 */     public static final Integer TIMES_RECORD_WEB_SERVICE_ID = new Integer(103);
/* 605 */     public static final Integer TAILOR_SHOP_WEB_SERVICE_ID = new Integer(998);
/*     */     
/* 607 */     public static final Integer GREEN_MORTGAGE_WEB_SERVICE_ID = new Integer(999); } public static final String GET_ORDER_DETAIL_OMS_SOFTLINE = "${msgGetOrderDetailSoftLine}"; public static final String ORDER_LOAD_SL = "${requestOrderLoadSL}"; public static final String GET_REMISION_FOLIO = "${remisionFolio}"; public static final String GET_VAS_PAYMENT_INFORMATION = "${vasPaymentInformation}"; public static final String GET_VAS_PAYMENT_NUM_ORDER = "${vasNumOrden}"; public static final String GET_VAS_PAYMENT_NUM_STORE = "${vasNumStore}"; public static final String GET_VAS_NOTIFICATION_PAYMENT_MADE = "${vasNotificationPaymentMade}"; public static final String GET_VAS_ORDER_ID = "${vasOrderId}"; public static final String GET_VAS_NOTIFICATION_DATA = "${vasNotificationData}"; public static final String GET_APPLECARE_DISPOSITIVO = "${dispositivoAppleCare}"; public static final String GET_APPLECARE_CORREO = "${correoAppleCare}"; public static final String GET_APPLECARE_DEVOLUCION = "${devolucionAppleCare}"; public static final String GET_SAMSUNG_SALES_APROV_PLAN = "${getAprovSalesCare}"; public static final String appleCareShipTo = "668702"; public static final String appleCareLangCodeDevice = "es"; public static final String appleCareTimeZoneDevice = "360"; public static final String appleCarePocLanguageDevice = "ESP"; public static final String appleCarePocDeliveryPreference = "E"; public static final String appleCarePurchaseOrderNumbere = "LIV"; public static final String appleCarecancelReasonCode = "01"; public static final String APPLE_CARE_COUNTRY_CODE = "MEX"; public static final String MAIL_DUMMY_CARE = "liverpoolMex@gmail.com"; public static final String INTL_CURRENCY_ISO_CODE = "USD"; public static final String INTL_CURRENCY_ISO_CODE_MXN = "MXN";
/*     */   public static final String INTERNATIONAL_BT = "INTBTMKP";
/*     */   public static final String INTERNATIONAL_SL = "INTSLMKP";
/*     */   public static final String MKP_BT = "MKPBT";
/*     */   public static final String MKP_SL = "MKPSL";
/*     */   public static final String STATUS_ERROR_404 = "404";
/*     */   public static final String AVAILABLE_COUPON_GRAVTY = "${availableCouponGravity}";
/*     */   public static final String REDEMPTION_COUPON_GRAVTY = "${redemptionCouponGravity}";
/*     */   public static final String CANCEL_COUPON_GRAVTY = "${cancelCouponGravity}";
/*     */   public static final String GET_VARIANTES_PDP_MARKETPLACE = "${getVariantesPDPMarketplace}";
/*     */   public static final String GET_GENERICOS_PLP_MARKETPLACE = "${getGenericoPLPMarketplace}";
/*     */   public static final String GET_SELLER_OFFER_MARKETPLACE = "${getSellerOfferMarketplace}";
/*     */   public static final String GET_BUILDER_INVENTORY_MARKETPLACE = "${builderInventoryMarketplace}";
/*     */   public static final String GET_BUILDER_CREATE_MARKETPLACE = "${builderCreateMarketplace}";
/*     */   public static final String CHANGE_INVENTORY_MARKETPLACE = "${changeInventoryMarketplace}";
/*     */   public static final String MKP_ID_USER = "${idUser}";
/*     */   public static final String MKP_SKU = "${sku}";
/*     */   public static final String MKP_SOTORE_CODE = "${storeCode}";
/*     */   public static final String MKP_TERMINAL_CODE = "${terminalCode}";
/*     */   public static final String MKP_ZIP = "${zip}";
/*     */   public static final String MKP_NUMBER_OF_ITEMS_PER_PAGE = "${numberOfItemsPerPage}";
/*     */   public static final String MKP_SEARCH_STRING = "${searchString}";
/*     */   public static final String MKP_PAGE_NUMBER = "${pageNumber}";
/*     */   public static final String MKP_SKU_ID = "${skuId}";
/*     */   public static final String MKP_SKU_LIST = "${skuList}";
/*     */   public static final String MKP_OFFER_ID = "${offerId}";
/*     */   public static final String REQUEST_IDENTIFICACION_BIOMETRICA = "${requestIdentificacionBiometrica}";
/*     */   public static final String ID_FIMPE = "${id_fimpe}";
/*     */   public static final String MSR_CONSULTA_DIRECCION = "${requestMesaDireccion}";
/*     */   public static final String ADDRESS_FIELD_PREFIX = "ADDRESSFIELDPREFIX";
/*     */   public static final String CHANGE_INVENTORY_MESA = "${ChangeInventoryMesa}";
/*     */   public static final String CHANGE_STATUS_OVREM = "${changeStatusOVREM}";
/*     */   public static final String CLIENTE_BOLETA_DEV = "${ClienteBoleta}";
/*     */   public static final String GIFT_TABLE_UPGRADE = "giftTableUpgrade";
/*     */   public static final String AUTENTICATION_CREDENTIALS = "${requestAutenticationDulceria}";
/*     */   public static final String ARTICLES_CANDIS = "${requestArticlesCandis}";
/*     */   
/*     */   public static interface OptionButton {
/*     */     public static final String ACCEPT_BUTTON = "acceptButton";
/*     */     public static final String CANCEL_BUTTON = "cancelButton";
/*     */     public static final String RETURN_BUTTON = "returnButton";
/*     */   }
/*     */   
/*     */   public static interface CODI { public static final String DESCRIPTOR_CODI = "C O D I"; }
/*     */   
/*     */   public static interface CdpRequest {
/*     */     public static final String CUSTOMER_DATA = "${customerData}";
/*     */     public static final String ONLINE_TOKEN = "${onlineTokenRequest}";
/*     */     public static final String UPDATE_CUSTOMER_DATA = "${updateCostumerData}";
/*     */     public static final String SEND_VIRTUAL_TICKET = "${sendVirtualTicket}";
/*     */     public static final String GET_CLIENTE_CONTACTO = "${getClienteContacto}";
/*     */     public static final String ADD_CLIENTE = "${addCliente}";
/*     */     public static final String UPDATE_CLIENTE = "${updateCliente}";
/*     */     public static final String UPDATE_EMAIL_CLIENTE = "${updateEmailCliente}";
/*     */     public static final String GET_ORDER_SOMS = "${getOrderSoms}";
/*     */     public static final String GET_BOLETAS = "${getBoletas}";
/*     */   }
/*     */   
/*     */   public static interface MarketplaceMirakl { public static final String CHANGE_INDICATOR_LEVEL_ORDER = "${changeIndicatorLevelOrder}";
/*     */     public static final String GET_STATUS_ITEM = "${getStatusItemMKP}";
/*     */     public static final String SAP_ECC = "${cancelDevEcommerce}"; }
/* 668 */   public static final Integer ESTIMATED_DELIVERY_DATE_OMS_SUCCESS_CODE = new Integer(0);
/*     */   
/*     */   public static interface DevolucionProsa {
/*     */     public static final String GET_INFO_TRANSACTION = "${getInfoTransaction}"; }
/*     */   
/*     */   public static interface Omnicanal {
/*     */     public static final String GET_ESTIMATED_DATE = "${getEstimatedDate}"; }
/*     */   
/* 676 */   public static interface PaymentMethod { public static final Integer HIPOTECA_VERDE = new Integer(20); }
/*     */ 
/*     */ 
/*     */   
/*     */   public static interface TipoOms
/*     */   {
/*     */     public static final String SOFTLINE = "0";
/*     */     
/*     */     public static final String BIG_TICKET = "1";
/*     */     
/*     */     public static final String MESA_REGALOS = "2";
/*     */     
/*     */     public static final String MARKET_PLACE = "3";
/*     */     public static final String OMINICAL = "4";
/*     */     public static final String CREACION_ORDEN = "5";
/*     */     public static final String CREACION_ORDEN_SL = "6";
/*     */     public static final int SPLIT_SIZE_CREACION_ORDEN_SL = 2;
/*     */     public static final int ITEMS_SIZE_CREACION_ORDEN_SL = 2;
/*     */   }
/*     */   
/*     */   public static interface MessengerOms
/*     */   {
/*     */     public static final String MSG_NOT_CANCELABLE = "N";
/*     */     public static final String RESPONSE_CODE_DEFAULT = "responseCodeDefault";
/*     */     public static final String AUTHORIZATION_CODE_DEFAULT = "authorizationCodeDefault";
/*     */     public static final String RESPONSE_MESSAGE_DEFAULT = "responseMessageDefault";
/*     */   }
/*     */   
/*     */   public static interface MessageTypeVtolForGuga
/*     */   {
/*     */     public static final String VTOL_GUGA_WAIT_RESPONSE = "1";
/*     */     public static final String VTOL_GUGA_CONSULT = "0";
/*     */     public static final String VTOL_GUGA_EJECUTAR = "2";
/*     */     public static final String VTOL_GUGA_NO_RESPONSE_REVERSE = "7";
/*     */     public static final String VTOL_GUGA_CANCEL_REVERSE = "5";
/*     */     public static final String VTOL_GUGA_CANCEL = "7";
/*     */   }
/*     */   
/*     */   public static interface OptionsOfPaymentOfServicesAndExternalCard
/*     */   {
/*     */     public static final String OPTION_PAYMENT_OF_SERVICE = "paymentOfService";
/*     */     public static final String OPTION_SELECTION_CARD_FLOW = "selectionCardFlow";
/*     */     public static final String OPTION_PAYMENT_OF_CARD = "0";
/*     */     public static final String OPTION_CONSULT_CARD = "1";
/*     */     public static final String OPTION_CARD_CASH_WITHDRAWAL = "2";
/*     */   }
/*     */   
/*     */   public static interface RefundItemMkpWeb
/*     */   {
/* 725 */     public static final Integer DESC_STATUS = new Integer(2);
/* 726 */     public static final Integer DESC_TYPE_DEV = new Integer(1);
/*     */   }
/*     */   
/*     */   public static interface SBBCreditoConsumo {
/*     */     public static final String CONSULT_BALANCE_CREDITO_CONSUMO_BODY = "${msgSbbCC}";
/*     */   }
/*     */   
/*     */   public static interface SimTelcel {
/*     */     public static final String CONSULT_CITIES_BY_REGION_BODY = "${msgConsultCitiesByRegion}";
/*     */     public static final String CONSULT_SIM_STATUS_BODY = "${msgConsultSimStatus}";
/*     */     public static final String SIM_ACTIVATION_BODY = "${msgSimActivation}";
/*     */     public static final int SIM_TELCEL_REGION_9 = 9;
/*     */     public static final int SIM_TELCEL_REGION_9_CODE_LENGHT = 19;
/*     */     public static final int SIM_TELCEL_DEFAULT_REGION_CODE_LENGHT = 18;
/*     */     public static final int IMEI_DEFAULT_CODE_LENGHT = 15;
/*     */   }
/*     */   
/*     */   public static interface ConsultaContratosCancelados {
/*     */     public static final String WS_CONSULTA_CONTRATOS_CANCELADOS = "${msgConsultaContratosCancelados}";
/*     */     public static final String WS_CONFIRMACION_CANCELACION_AUTOMATIC = "${msgConfirmacionCancelacion}";
/*     */   }
/*     */   
/*     */   public static interface CDPRefound {
/*     */     public static final String GET_ORDER_DETAIL_BODY = "${msgCdpGetOrderDetail}";
/*     */     public static final String UPDATE_ORDER_DETAIL_BODY = "${msgCdpUpdateOrderDetail}";
/*     */   }
/*     */   
/*     */   public static interface TelephoneOperator {
/*     */     public static final String TELCEL = "TELCEL";
/*     */     public static final String ATT = "ATT";
/*     */     public static final String MOVISTAR = "MOVISTAR";
/*     */     public static final String VIRGIN = "VIRGIN";
/*     */   }
/*     */   
/*     */   public static interface RechargeAmount {
/*     */     public static final String DIEZ = "10";
/*     */     public static final String VEINTE = "20";
/*     */     public static final String TREINTA = "30";
/*     */     public static final String CUARENTA = "40";
/*     */     public static final String CINCUENTA = "50";
/*     */     public static final String SESENTA = "60";
/*     */     public static final String SETENTA = "70";
/*     */     public static final String CIEN = "100";
/*     */     public static final String CIENTOVEINTE = "120";
/*     */     public static final String CIENTOCUARENTA = "140";
/*     */     public static final String CIENTOCINCUENTA = "150";
/*     */     public static final String DOSCIENTOS = "200";
/*     */     public static final String TRESCIENTOS = "300";
/*     */     public static final String QUINIENTOS = "500";
/*     */     public static final String MIL = "1000";
/*     */   }
/*     */   
/*     */   public static interface VirtualTicket {
/*     */     public static final String CHANNEL = "MAIL";
/*     */     public static final String BRAND = "LIV";
/*     */     public static final String MESSAGE_CODE = "0000";
/*     */   }
/*     */   
/*     */   public static interface GravtyMessage {
/*     */     public static final String OFFER_ACTIONS = "offer_actions";
/*     */     public static final String OFFER_ID = "offer_id";
/*     */   }
/*     */   
/*     */   public static interface CustomerMessage {
/*     */     public static final String ID_CLIENTE = "id_cliente";
/*     */     public static final String ID_CLIENTE_TICKET_ELECTRONICO = "id_cliente_ticket_electronico";
/*     */     public static final String NOMBRE = "nombres";
/*     */     public static final String APELLIDO_PATERNO = "apellido_paterno";
/*     */     public static final String APELLIDO_MATERNO = "apellido_materno";
/*     */     public static final String NUMERO_CELULAR = "numero_celular";
/*     */     public static final String ID_MDM = "id_mdm";
/*     */     public static final String ID_ATG = "id_atg";
/*     */     public static final String CORREO_ELECTRONICO = "correo_electronico";
/*     */     public static final String FORMA_PAGO = "forma_pago";
/*     */     public static final String TIPO_FORMA_PAGO = "tipo_forma_pago";
/*     */     public static final String BANDERA_REVISION_EMAIL = "banderaRevisionEmail";
/*     */     public static final String EMAIL_INVALIDO = "mail_invalido";
/*     */     public static final String BANDERA_EMAIL_VALIDO = "bandera_email_valido";
/*     */     public static final String BANDERA_CELULAR_VALIDO = "bandera_celular_valido";
/*     */   }
/*     */   
/*     */   public static interface TypeClothing {
/*     */     public static final String SUITS = "0";
/*     */     public static final String DRESSES = "1";
/*     */   }
/*     */   
/*     */   public static interface VasClothing {
/*     */     public static final String PREFIX_SUITS = "VRT";
/*     */     public static final String PREFIX_DRESSES = "VRV";
/*     */   }
/*     */   
/*     */   public static interface Xtend {
/*     */     public static final String ACCOUNT_PRESUPUESTO = "ExtendP2";
/*     */     public static final String ACCOUNT_MSI = "ExtendP1";
/*     */   }
/*     */   
/*     */   public static interface WalletPayment {
/*     */     public static final String TYPE_NORMAL = "1";
/*     */     public static final String TYPE_LPC = "2";
/*     */   }
/*     */   
/*     */   public static interface paymentTokapay {
/*     */     public static final String REQUEST_CREATE_PAYMENT_ORDER = "${CreatePaymentOrder}";
/*     */     public static final String REQUEST_PAYMENT_RESULT_INQUIRY = "${paymentResultInquiry}";
/*     */     public static final String REFUND_APPLY_TOKAPAY = "${requestRefundApply}";
/*     */     public static final String REFUND_RESULT_QUERY_TOKAPAY = "${requestRefundResultQuery}";
/*     */     public static final String PAYMENT_ID_TOKAPAY = "${paymentId}";
/*     */   }
/*     */   
/*     */   public static interface ResponseTokapay {
/*     */     public static final String RESULT = "result";
/*     */     public static final String RESULT_STATUS = "resultStatus";
/*     */     public static final String RESULT_CODE = "resultCode";
/*     */     public static final String RESULT_MESSAGE = "resultMessage";
/*     */     public static final String MERCHANT_TRANS_ID = "merchantTransId";
/*     */     public static final String PAYMENT_ID = "paymentId";
/*     */     public static final String RESULT_STATUS_SUCCESS = "S";
/*     */     public static final String RESULT_STATUS_FAILED = "F";
/*     */     public static final String RESULT_STATUS_UNKNOWN = "U";
/*     */     public static final String RESULT_STATUS_ACCEPTED = "A";
/*     */     public static final int PAYMENT_ID_SUCCESS_LENGTH = 33;
/*     */     public static final String GENERIC_ORDER_CREATION_ERROR_MSG = "No se pudo crear la orden de pago, favor de reintentar";
/*     */     public static final String GENERIC_CONNECTION_TIMEOUT_MSG = "Ocurrió un error de datos o de conexión con el servicio, intente nuevamente.";
/*     */   }
/*     */   
/*     */   public static interface ResponsePaymentResultInquiryTokapay {
/*     */     public static final String RESULT = "result";
/*     */     public static final String RESULT_STATUS = "resultStatus";
/*     */     public static final String RESULT_CODE = "resultCode";
/*     */     public static final String RESULT_MESSAGE = "resultMessage";
/*     */     public static final String PAYMENT_ID = "paymentId";
/*     */     public static final String PAYMENT_REQUEST_ID = "paymentRequestId";
/*     */     public static final String PAYMENT_AMOUNT = "paymentAmount";
/*     */     public static final String PAYMENT_AMOUNT_VALUE = "value";
/*     */     public static final String PAYMENT_AMOUNT_CURRENCY = "currency";
/*     */     public static final String PAYMENT_TIME = "paymentTime";
/*     */     public static final String PAYMENT_CREATE_TIME = "paymentCreateTime";
/*     */     public static final String PAYMENT_STATUS = "paymentStatus";
/*     */     public static final String PAYMENT_RESULT_CODE = "paymentResultCode";
/*     */     public static final String PAYMENT_RESULT_MESSAGE = "paymentResultMessage";
/*     */     public static final String PAYMENT_METHOD = "paymentMethod";
/*     */     public static final String CARD_NUMBER = "cardNumber";
/*     */     public static final String PAYMENT_STATUS_SUCCESS = "SUCCESS";
/*     */     public static final String PAYMENT_STATUS_FAILED = "FAILED";
/*     */     public static final String PAYMENT_STATUS_PROCESSING = "PROCESSING";
/*     */   }
/*     */   
/*     */   public static interface WarningType {
/*     */     public static final String GIFT_TABLE = "GiftTable";
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\ConstantsLiverpool.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */