/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.printer;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.activities.impl.RepresentationsFactory;
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcAdditionalDataRequiredException;
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.representations.TicketData;
/*     */ import com.synthesis.bridge.bcore.business.rules.printer.GeneratePrinterDocumentRule;
/*     */ import com.synthesis.bridge.bcore.business.util.DateUtils;
/*     */ import com.synthesis.bridge.bcore.business.util.printer.vcl.Basic4690PrinterCommandParser;
/*     */ import com.synthesis.bridge.bcore.business.util.printer.vcl.IPrinterCommandParser;
/*     */ import com.synthesis.bridge.bcore.business.util.printer.vcl.StarSMT300PrinterCommandParser;
/*     */ import com.synthesis.bridge.bcore.business.util.printer.vcl.VCLPrinterCommand;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*     */ import com.synthesis.bridge.bcore.daos.ITerminalStateDAO;
/*     */ import com.synthesis.bridge.bcore.entities.TerminalOptions;
/*     */ import com.synthesis.bridge.bcore.entities.TerminalState;
/*     */ import com.synthesis.bridge.bcore.entities.requests.FieldRequest;
/*     */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.Transaction;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*     */ import com.synthesis.bridge.liverpool.bcore.ConstantsLiverpoolModel;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.activities.impl.RepresentationsLiverpoolFactory;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.representations.TicketDataLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.util.printer.vcl.Basic4690LiverpoolPrinterCommandParser;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.util.printer.vcl.BasicElectronicJournalCommandParser;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.util.printer.vcl.FormatUtilsLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.util.printer.vcl.ImageLivepoolPrinterCommandParser;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.util.printer.vcl.JposPOSPrinterCommandParser;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.util.printer.vcl.StarSMT300LiverpoolPrinterCommandParser;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.util.printer.vcl.StarTsp650PrinterCommandParser;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.util.printer.vcl.SunmiLiverpoolPrinterCommandParser;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.PresupuestoRelojesDTO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.PaymentsTotalizeUtil;
/*     */ import java.io.ByteArrayOutputStream;
/*     */ import java.io.File;
/*     */ import java.io.IOException;
/*     */ import java.text.SimpleDateFormat;
/*     */ import java.util.ArrayList;
/*     */ import java.util.Date;
/*     */ import java.util.List;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ import org.apache.log4j.Logger;
/*     */ import org.apache.velocity.tools.generic.EscapeTool;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class GeneratePrinterDocumentLiverpoolRule
/*     */   extends GeneratePrinterDocumentRule
/*     */ {
/*  60 */   private static final Logger logger = Logger.getLogger(GeneratePrinterDocumentLiverpoolRule.class);
/*     */   
/*     */   public static final String QUOTE = "\"";
/*     */   public static final String STR_DELIMITER = ",";
/*     */   public static final String END_LINE = "\",\"";
/*  65 */   public static final byte[] CRLF = new byte[] { 13, 10 };
/*     */   
/*     */   protected String doIt(Context context) {
/*  68 */     Integer stationType = (Integer)context.get("printerStationType");
/*  69 */     Transaction transaction = (Transaction)context.get("transaction");
/*     */     
/*  71 */     boolean isConsulting = context.getBool("consulting", false);
/*     */     
/*  73 */     if (stationType != null && stationType.equals(new Integer(3)) && isConsulting) {
/*  74 */       StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*     */ 
/*     */       
/*  77 */       if (storeOptions != null && !storeOptions.isTraceConsulta()) {
/*  78 */         return null;
/*     */       }
/*  80 */       TicketData ticketData = RepresentationsLiverpoolFactory.createForCardBalance(context);
/*  81 */       context.put("ticketDataToPrinter", ticketData);
/*     */     } 
/*     */ 
/*     */     
/*  85 */     if (stationType == null) {
/*  86 */       OperatorSession session = (OperatorSession)context.get("session");
/*  87 */       session.addFieldRequest(new FieldRequest("printerStationType", "alphanumeric"));
/*  88 */       throw new BcAdditionalDataRequiredException(session.getFieldRequests(), 51198);
/*     */     } 
/*     */ 
/*     */ 
/*     */     
/*  93 */     boolean training = false;
/*  94 */     if (transaction != null) {
/*  95 */       training = transaction.isTrainingModeFlag();
/*     */     }
/*     */ 
/*     */     
/*  99 */     boolean noProcess = (training && !stationType.equals(new Integer(3)));
/* 100 */     if (noProcess) {
/* 101 */       return null;
/*     */     }
/* 103 */     if (stationType.equals(new Integer(3))) {
/*     */ 
/*     */ 
/*     */       
/* 107 */       if (transaction != null) {
/* 108 */         TicketData ticketData = RepresentationsFactory.createTicketData(transaction, context);
/* 109 */         context.put("ticketDataToPrinter", ticketData);
/*     */       } 
/*     */ 
/*     */       
/* 113 */       if (transaction != null) {
/* 114 */         context.put("printerTemplate", "transaction.vcl");
/*     */       }
/*     */ 
/*     */       
/* 118 */       if (training) {
/* 119 */         context.put("printerTemplate", "training.vcl");
/*     */       }
/*     */     } 
/*     */ 
/*     */     
/* 124 */     if (context.get("printerTemplate") == null) {
/* 125 */       context.put("printerTemplate", "transaction.vcl");
/*     */     }
/*     */     
/* 128 */     String returnResult = null;
/*     */     
/*     */     try {
/* 131 */       returnResult = super.doIt(context);
/* 132 */     } catch (Exception ex) {
/* 133 */       logger.error("error al obtener result: ", ex);
/*     */     } 
/*     */     
/* 136 */     if (context.get("printerErrorVclCode") != null) {
/* 137 */       Integer code = (Integer)context.get("printerErrorVclCode");
/* 138 */       if (code.intValue() == 60003)
/*     */       {
/* 140 */         throw BcBusinessExceptionFactory.create(11289);
/*     */       }
/*     */     } 
/*     */ 
/*     */     
/* 145 */     if (stationType.equals(new Integer(3))) {
/*     */       try {
/* 147 */         List resultList = (List)context.get("printerDocuments");
/*     */         
/* 149 */         String result = "";
/*     */         
/* 151 */         if (resultList != null && resultList.size() > 0) {
/* 152 */           result = resultList.get(0);
/*     */         }
/*     */         
/* 155 */         logger.debug(result);
/* 156 */         int numStrings = cantidadOcurrencias(result, "\",\"");
/*     */ 
/*     */         
/* 159 */         if (result.endsWith("\",\"")) {
/* 160 */           result = result.substring(0, result.length() - 2);
/*     */         }
/*     */         
/* 163 */         TicketData ticketData = (TicketData)context.get("ticketDataToPrinter");
/*     */         
/* 165 */         String terminalCode = (transaction != null) ? transaction.getTerminalCode() : ticketData.getTerminalCode();
/* 166 */         Date date = (transaction != null) ? transaction.getBeginDateTime() : ticketData.getDate();
/*     */         
/* 168 */         String header = createHeader(terminalCode, date, numStrings, context);
/* 169 */         result = header + "\",\"" + result + new String(CRLF);
/* 170 */         context.put("gsaEj", result.getBytes("ISO-8859-1"));
/* 171 */       } catch (IOException e) {
/* 172 */         logger.error("Error generando Journal: " + e, e);
/* 173 */       } catch (Exception e) {
/* 174 */         logger.error("Error generando Journal: " + e, e);
/*     */       } 
/*     */     }
/*     */     
/* 178 */     return returnResult;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   protected String getPath(Context context) {
/* 185 */     if (System.getProperty("vouchers.conf") != null) {
/* 186 */       return System.getProperty("bcPath", "") + System.getProperty("vouchers.conf");
/*     */     }
/*     */     
/* 189 */     if (System.getProperty("appEnvType", "null").equals("test")) {
/* 190 */       return System.getProperty("vouchers.conf", "src/main/config/vouchers/");
/*     */     }
/*     */     
/* 193 */     TerminalOptions terminalOptions = (TerminalOptions)context.get("terminalOptions");
/* 194 */     return System.getProperty("bcPath", "") + terminalOptions.getPrinterConfigurationPath();
/*     */   }
/*     */   
/*     */   protected void loggerPath(Context context) {
/* 198 */     logger.debug("FilesAccessHelper.BC_PATH: " + System.getProperty("bcPath", ""));
/* 199 */     File bcPath = new File(System.getProperty("bcPath", ""));
/* 200 */     logger.debug("bcPath existe?: " + bcPath.exists());
/* 201 */     if (bcPath.exists()) {
/* 202 */       if (bcPath.listFiles() != null) {
/* 203 */         for (int i = 0; i < (bcPath.listFiles()).length; i++) {
/* 204 */           File file = bcPath.listFiles()[i];
/* 205 */           logger.debug("Archivos dentro de bcPath: " + file.getName());
/*     */         } 
/*     */       }
/*     */       
/* 209 */       if (System.getProperty("vouchers.conf") != null) {
/* 210 */         logger.debug("vouchers.conf: " + System.getProperty("vouchers.conf"));
/* 211 */         File vouchersConf = new File(System.getProperty("vouchers.conf"));
/* 212 */         logger.debug("vouchers.conf existe?: " + vouchersConf.exists());
/* 213 */         if (vouchersConf.exists() && 
/* 214 */           vouchersConf.listFiles() != null) {
/* 215 */           for (int i = 0; i < (vouchersConf.listFiles()).length; i++) {
/* 216 */             File file = vouchersConf.listFiles()[i];
/* 217 */             logger.debug("Archivos dentro de vouchersConf: " + file.getName());
/*     */           } 
/*     */         }
/*     */       } 
/*     */     } 
/*     */   }
/*     */   
/*     */   protected IPrinterCommandParser getParser(String path, Context context) {
/*     */     StarSMT300PrinterCommandParser starSMT300PrinterCommandParser;
/* 226 */     IPrinterCommandParser parser = null;
/* 227 */     Integer stationType = (Integer)context.get("printerStationType");
/* 228 */     String stationName = (String)context.get("printerTypeName");
/*     */ 
/*     */     
/* 231 */     if ("1004".equalsIgnoreCase(stationName)) {
/* 232 */       logger.debug("STATION_PRINTER_TYPE_OTHER...." + path);
/* 233 */       BasicElectronicJournalCommandParser basicElectronicJournalCommandParser = BasicElectronicJournalCommandParser.build(path);
/*     */     
/*     */     }
/* 236 */     else if (stationType.intValue() == ConstantsLiverpoolModel.PrintsStationsType.PRINTER_STATION_TYPE_4610.intValue()) {
/* 237 */       logger.debug("PRINTER_STATION_TYPE_4610...." + path);
/* 238 */       Basic4690PrinterCommandParser basic4690PrinterCommandParser = Basic4690LiverpoolPrinterCommandParser.build(path);
/* 239 */     } else if (stationType.intValue() == ConstantsLiverpoolModel.PrintsStationsType.PRINTER_STATION_TYPE_JAVAPOS.intValue()) {
/* 240 */       logger.debug("PRINTER_STATION_TYPE_JAVAPOS...." + path);
/* 241 */       JposPOSPrinterCommandParser jposPOSPrinterCommandParser = JposPOSPrinterCommandParser.build(path);
/* 242 */     } else if (stationType.intValue() == ConstantsLiverpoolModel.PrintsStationsType.PRINTER_STATION_TYPE_SMT_650.intValue()) {
/* 243 */       logger.debug("PRINTER_STATION_TYPE_SMT_650...." + path);
/* 244 */       StarTsp650PrinterCommandParser starTsp650PrinterCommandParser = StarTsp650PrinterCommandParser.build(path);
/* 245 */     } else if (stationType.intValue() == ConstantsLiverpoolModel.PrintsStationsType.PRINTER_STATION_TYPE_SMT_300.intValue()) {
/* 246 */       logger.debug("StarSMT300LiverpoolPrinterCommandParser: ");
/* 247 */       starSMT300PrinterCommandParser = StarSMT300LiverpoolPrinterCommandParser.build(path);
/* 248 */     } else if (stationType.intValue() == ConstantsLiverpoolModel.PrintsStationsType.PRINTER_STATION_TYPE_IMAGE.intValue()) {
/* 249 */       logger.debug("ImageLiverpoolPrinterCommandParser: " + path);
/* 250 */       ImageLivepoolPrinterCommandParser imageLivepoolPrinterCommandParser = ImageLivepoolPrinterCommandParser.build(path);
/* 251 */     } else if (stationType.intValue() == ConstantsLiverpoolModel.PrintsStationsType.PRINTER_STATION_TYPE_SUNMI.intValue()) {
/* 252 */       logger.debug("SunmiLiverpoolPrinterCommandParser: " + path);
/* 253 */       starSMT300PrinterCommandParser = SunmiLiverpoolPrinterCommandParser.build(path);
/*     */     } 
/*     */     
/* 256 */     FormatUtilsLiverpool.STATION_PARSER = (IPrinterCommandParser)starSMT300PrinterCommandParser;
/*     */ 
/*     */     
/* 259 */     return (IPrinterCommandParser)starSMT300PrinterCommandParser;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   protected VCLPrinterCommand getCommand(Integer stationType, Context context, String directory, String template, TicketData ticketData) throws Exception {
/*     */     VCLPrinterCommand command;
/* 267 */     Transaction transaction = (Transaction)context.get("transaction");
/* 268 */     List list = PaymentsTotalizeUtil.totalizePayments(ticketData.getPayments());
/*     */     
/* 270 */     PresupuestoRelojesDTO prd = (PresupuestoRelojesDTO)context.get("presupuestoRelojesData");
/*     */     
/* 272 */     if (stationType.intValue() == ConstantsLiverpoolModel.PrintsStationsType.PRINTER_STATION_TYPE_SUNMI.intValue()) {
/* 273 */       stationType = ConstantsLiverpoolModel.PrintsStationsType.PRINTER_STATION_TYPE_SMT_300;
/*     */     }
/*     */ 
/*     */     
/* 277 */     if (stationType.equals(new Integer(3))) {
/*     */       
/* 279 */       Date date = (transaction != null) ? transaction.getBeginDateTime() : ticketData.getDate();
/* 280 */       SimpleDateFormat sdf = DateUtils.FORMATTER_HHmm_COLON;
/*     */       
/* 282 */       String time = (transaction != null) ? sdf.format(transaction.getBeginDateTime()) : sdf.format(ticketData.getDate());
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */       
/* 300 */       command = VCLPrinterCommand.build(directory + "/templates/" + template, stationType.intValue()).putParameter("ticket", ticketData).putParameter("paymentsTotalized", list).putParameter("store", ((TicketDataLiverpool)ticketData).getStoreData()).putParameter("service", ((TicketDataLiverpool)ticketData).getServiceData()).putParameter("monedero", ((TicketDataLiverpool)ticketData).getMonederoData()).putParameter("vale", ((TicketDataLiverpool)ticketData).getValeData()).putParameter("accountPayment", ((TicketDataLiverpool)ticketData).getAccountPaymentData()).putParameter("balance", ((TicketDataLiverpool)ticketData).getBalanceData()).putParameter("date", date).putParameter("time", time).putParameter("totals", ((TicketDataLiverpool)ticketData).getTotalsData()).putParameter("cutPaper", Boolean.TRUE).putParameter("FormatUtils", FormatUtilsLiverpool.class).putParameter("presupuestoRelojesData", prd).putParameter("terminalReportData", ((TicketDataLiverpool)ticketData).getTerminalReportData()).putParameter("descriptionData", ((TicketDataLiverpool)ticketData).getStoreDescriptionData()).putParameter("esc", new EscapeTool());
/*     */     }
/*     */     else {
/*     */       
/* 304 */       SimpleDateFormat sdf = DateUtils.FORMATTER_HHmm_COLON;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */       
/* 329 */       command = VCLPrinterCommand.build(directory + "/templates/" + template, stationType.intValue()).putParameter("ticket", ticketData).putParameter("paymentsTotalized", list).putParameter("store", ((TicketDataLiverpool)ticketData).getStoreData()).putParameter("service", ((TicketDataLiverpool)ticketData).getServiceData()).putParameter("monedero", ((TicketDataLiverpool)ticketData).getMonederoData()).putParameter("vale", ((TicketDataLiverpool)ticketData).getValeData()).putParameter("accountPayment", ((TicketDataLiverpool)ticketData).getAccountPaymentData()).putParameter("date", ticketData.getDate()).putParameter("time", sdf.format(ticketData.getDate())).putParameter("cutPaper", Boolean.TRUE).putParameter("budget", ((TicketDataLiverpool)ticketData).getBudgetData()).putParameter("giftsPlan", ((TicketDataLiverpool)ticketData).getGiftsPlanData()).putParameter("somsOrder", ((TicketDataLiverpool)ticketData).getSomsOrderData()).putParameter("balance", ((TicketDataLiverpool)ticketData).getBalanceData()).putParameter("bmerPoints", ((TicketDataLiverpool)ticketData).getPuntosBancomerData()).putParameter("totals", ((TicketDataLiverpool)ticketData).getTotalsData()).putParameter("FormatUtils", FormatUtilsLiverpool.class).putParameter("presupuestoRelojesData", prd).putParameter("terminalReportData", ((TicketDataLiverpool)ticketData).getTerminalReportData()).putParameter("descriptionData", ((TicketDataLiverpool)ticketData).getStoreDescriptionData()).putParameter("ticketLlevaDevuelve", ((TicketDataLiverpool)ticketData).getTicketLlevaDevuelve()).putParameter("pifWarrantyMessage", ((TicketDataLiverpool)ticketData).getPifWarrantyMessage()).putParameter("accountHasPIF", ((TicketDataLiverpool)ticketData).getAccountHasPIF()).putParameter("masterCardPoints", ((TicketDataLiverpool)ticketData).getPuntosMasterCardData()).putParameter("messageWarrantyAssurance", ((TicketDataLiverpool)ticketData).getMessageWarrantyAssurance()).putParameter("printerType", stationType.toString()).putParameter("esc", new EscapeTool());
/*     */     } 
/*     */     
/* 332 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*     */     try {
/* 334 */       logger.debug("Ticket voidFlag->: " + ((TicketDataLiverpool)ticketData).isTicketVoidFlag());
/* 335 */     } catch (Exception e) {
/* 336 */       logger.error(e, e);
/*     */     } 
/*     */     
/* 339 */     if (storeOptions == null) {
/* 340 */       storeOptions = new StoreLiverpoolOptions();
/*     */     }
/* 342 */     if (storeOptions.isNotSecureAccount()) {
/* 343 */       command.putParameter("notSecureAccount", "true");
/*     */     }
/* 345 */     return command;
/*     */   }
/*     */   
/*     */   private static int cantidadOcurrencias(String cadena, String patron) {
/* 349 */     int cant = 0;
/* 350 */     while (cadena.indexOf(patron) > -1) {
/* 351 */       cadena = cadena.substring(cadena.indexOf(patron) + patron.length(), cadena.length());
/* 352 */       cant++;
/*     */     } 
/* 354 */     return cant;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   private String createHeader(String terminalCode, Date ticketDate, int numStrings, Context context) throws IOException {
/* 360 */     ByteArrayOutputStream header = new ByteArrayOutputStream();
/* 361 */     Transaction transaction = (Transaction)context.get("transaction");
/*     */ 
/*     */ 
/*     */     
/* 365 */     header.write(16);
/*     */ 
/*     */     
/* 368 */     byte[] stringsQty = StringUtils.leftPad(String.valueOf(numStrings + 1), 3, "0").getBytes("ISO-8859-1");
/* 369 */     header.write(stringsQty);
/*     */     
/* 371 */     header.write(32);
/*     */     
/* 373 */     byte[] terminalNumber = StringUtils.leftPad(terminalCode, 3, "0").getBytes("ISO-8859-1");
/* 374 */     header.write(terminalNumber);
/*     */     
/* 376 */     header.write(32);
/*     */     
/* 378 */     SimpleDateFormat sdf = new SimpleDateFormat("MMdd");
/* 379 */     header.write(sdf.format(ticketDate).getBytes("ISO-8859-1"));
/* 380 */     header.write("001".getBytes("ISO-8859-1"));
/*     */ 
/*     */     
/* 383 */     header.write(1);
/* 384 */     String oper = "0";
/* 385 */     if (transaction != null && transaction.getUserName() != null && !transaction.getUserName().equals("")) {
/* 386 */       oper = transaction.getUserName();
/*     */     }
/* 388 */     header.write(oper.getBytes("ISO-8859-1"));
/* 389 */     header.write(0);
/*     */ 
/*     */     
/* 392 */     header.write(2);
/*     */     
/* 394 */     String trxType = "3";
/* 395 */     if (transaction != null) {
/* 396 */       if (transaction.getType().is(TransactionSubtypeLiverpool.CANCEL_TRANSACTION)) {
/* 397 */         trxType = "60";
/* 398 */       } else if (transaction instanceof TransactionLiverpool && ((TransactionLiverpool)transaction)
/* 399 */         .getAdditionalSubType().is(TransactionSubtype.TENDER_WITHDRAWAL)) {
/* 400 */         trxType = "81";
/* 401 */       } else if (transaction instanceof TransactionLiverpool && ((TransactionLiverpool)transaction)
/* 402 */         .getAdditionalSubType().is(TransactionSubtypeLiverpool.TERMINAL_CLOSE)) {
/* 403 */         trxType = "53";
/*     */       }
/*     */     
/*     */     } else {
/*     */       
/* 408 */       String terminalReportType = (String)context.get("reportTerminalType");
/* 409 */       if (terminalReportType != null) {
/* 410 */         terminalReportType = terminalReportType.toUpperCase();
/* 411 */         if (terminalReportType.equals("APERTURA") || terminalReportType
/* 412 */           .equals("CARGA")) {
/* 413 */           trxType = "0";
/*     */         }
/*     */       } 
/*     */     } 
/*     */     
/* 418 */     header.write(trxType.getBytes("ISO-8859-1"));
/* 419 */     header.write(0);
/*     */     
/* 421 */     header.write(3);
/* 422 */     String nTrx = "0";
/* 423 */     if (transaction != null && transaction.getTransactionID().getTransactionNumber() != null && 
/* 424 */       !transaction.getTransactionID().getTransactionNumber().toString().trim().equalsIgnoreCase("")) {
/* 425 */       nTrx = transaction.getTransactionID().getTransactionNumber().toString();
/*     */     } else {
/*     */       
/* 428 */       ITerminalStateDAO terminalStateDao = (ITerminalStateDAO)DaoFactory.create(ITerminalStateDAO.class);
/* 429 */       TerminalState terminalState = terminalStateDao.getTerminalStatusByCode(terminalCode);
/* 430 */       nTrx = String.valueOf(terminalState.getTransactionNumber());
/*     */     } 
/*     */     
/* 433 */     header.write(nTrx.getBytes("ISO-8859-1"));
/* 434 */     header.write(0);
/*     */ 
/*     */     
/* 437 */     header.write(4);
/* 438 */     header.write("0".getBytes("ISO-8859-1"));
/* 439 */     header.write(0);
/*     */     
/* 441 */     header.write(7);
/*     */     
/* 443 */     SimpleDateFormat sdfHora = new SimpleDateFormat("HH:mm");
/* 444 */     header.write(sdfHora.format(ticketDate).getBytes("ISO-8859-1"));
/* 445 */     header.write(0);
/*     */ 
/*     */     
/* 448 */     header.write(5);
/* 449 */     String montoTrx = "0";
/* 450 */     if (transaction instanceof TicketLiverpool) {
/* 451 */       TicketLiverpool ticket = (TicketLiverpool)transaction;
/* 452 */       if (ticket.getTotal() != null && !ticket.getTotal().toString().trim().equals("")) {
/* 453 */         if (ticket.getTotal().toString().endsWith(".00")) {
/* 454 */           montoTrx = ticket.getTotal().toString().split("[.]")[0];
/*     */         } else {
/* 456 */           montoTrx = ticket.getTotal().toString();
/*     */         } 
/*     */       }
/*     */     } 
/* 460 */     header.write(montoTrx.getBytes("ISO-8859-1"));
/* 461 */     header.write(0);
/*     */ 
/*     */ 
/*     */     
/* 465 */     header.write(8);
/* 466 */     byte[] stringQty = String.valueOf(numStrings).getBytes("ISO-8859-1");
/* 467 */     header.write(stringQty);
/* 468 */     header.write(0);
/*     */     
/* 470 */     header.write(11);
/*     */     
/* 472 */     SimpleDateFormat sdfFechaCompleta = new SimpleDateFormat("yyMMdd");
/* 473 */     header.write(sdfFechaCompleta.format(ticketDate).getBytes("ISO-8859-1"));
/* 474 */     header.write(0);
/*     */     
/* 476 */     return "\"" + header.toString();
/*     */   }
/*     */   
/*     */   protected List getTemplateList(Context context, String printerTemplate) {
/* 480 */     Integer stationType = (Integer)context.get("printerStationType");
/* 481 */     Transaction transaction = (Transaction)context.get("transaction");
/* 482 */     if (!stationType.equals(new Integer(3)) && 
/* 483 */       !printerTemplate.equals("puntosBmer.vcl") && 
/* 484 */       transaction != null && StringUtils.isBlank(printerTemplate)) {
/* 485 */       printerTemplate = "transaction.vcl";
/*     */     }
/*     */     
/* 488 */     List templateList = new ArrayList();
/* 489 */     String[] templates = printerTemplate.split(",");
/* 490 */     for (int i = 0; i < templates.length; i++) {
/* 491 */       templateList.add(templates[i].trim());
/*     */     }
/* 493 */     return templateList;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\printer\GeneratePrinterDocumentLiverpoolRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */