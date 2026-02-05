/*      */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm;
/*      */ 
/*      */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*      */ import com.synthesis.bridge.bcore.business.representations.EntryMethodData;
/*      */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*      */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*      */ import com.synthesis.bridge.bcore.core.Context;
/*      */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*      */ import com.synthesis.bridge.bcore.daos.ITerminalDAO;
/*      */ import com.synthesis.bridge.bcore.entities.transactions.ItemTicket;
/*      */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*      */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*      */ import com.synthesis.bridge.liverpool.bcore.business.util.PinpadUtil;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.TerminalLiverpoolOptions;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemTicketLiverpool;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.business.VtolStoreMessage;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionDevProsa;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*      */ import com.synthesis.bridge.liverpool.bcore.util.CardUtil;
/*      */ import com.synthesis.bridge.liverpool.bcore.util.PackUtil;
/*      */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*      */ import java.io.ByteArrayOutputStream;
/*      */ import java.io.UnsupportedEncodingException;
/*      */ import java.util.Iterator;
/*      */ import java.util.List;
/*      */ import org.apache.commons.lang.CharUtils;
/*      */ import org.apache.commons.lang.StringUtils;
/*      */ import org.apache.log4j.Logger;
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ public abstract class GenerateVtolStoreMessageRule
/*      */   extends BusinessAbstractRule
/*      */ {
/*      */   public static final String MESSAGE_TYPE_ESPERA_RESPUESTA = "0";
/*      */   public static final String MESSAGE_TYPE_SEARCH_PUNTOS_MASTER_CARD = "0";
/*      */   public static final String MESSAGE_TYPE_PUNTOS_MASTER_CARD = "1";
/*      */   public static final String MESSAGE_TYPE_PUNTOS_BANCOMER_CARD = "1";
/*      */   public static final String MESSAGE_TYPE_PUNTOS_MASTER_CARD_CARD_REVERSE = "2";
/*      */   public static final String MESSAGE_TYPE_SEARCH_LAST_TRANSACTION_PUNTOS_MASTER_CARD = "3";
/*      */   public static final String MESSAGE_TYPE_PUNTOS_BANCOMER_CARD_REVERSE = "3";
/*      */   public static final String MESSAGE_TYPE_NO_ESPERA_RESPUESTA = "4";
/*      */   public static final String MESSAGE_TYPE_REVERSO = "4";
/*      */   public static final String MESSAGE_TYPE_CANCELA_REVERSO = "5";
/*      */   public static final String MESSAGE_TYPE_DEVOLUCION = "6";
/*      */   public static final String MESSAGE_EGLOBAL_CANCEL = "7";
/*      */   public static final String MESSAGE_TYPE_SEARCH_PUNTOS_BANCOMER = "8";
/*      */   public static final String MESSAGE_TYPE_SALE_PUNTOS_BANCOMER = "9";
/*      */   public static final String MESSAGE_TYPE_SALE_NO_PUNTOS_BANCOMER = "1";
/*      */   public static final String MESSAGE_TYPE_REVERSE_PUNTOS_BANCOMER = "3";
/*      */   public static final String MESSAGE_TYPE_REVERSE_NO_PUNTOS_BANCOMER = "3";
/*      */   public static final String MESSAGE_TYPE_CONSULTA_NUM_TEL = "8";
/*      */   public static final String MESSAGE_TYPE_CONSULTA_QR = "9";
/*      */   public static final String MESSAGE_TYPE_COBRO_QR = "0";
/*      */   public static final String MESSAGE_TYPE_COBRO_NUM_TEL = "1";
/*      */   public static final String MESSAGE_TYPE_CONSULTA_NIP = "0";
/*      */   public static final String MESSAGE_TYPE_CARGA_LLAVE_SESION = "0";
/*      */   public static final String MESSAGE_TYPE_CARGA_LLAVE_MAESTRA = "1";
/*      */   public static final String MESSAGE_TYPE_SETEO_NIP = "1";
/*      */   public static final String MESSAGE_TYPE_EJECUTA_GUGA = "0";
/*      */   public static final String MESSAGE_TYPE_CONFIRMA_GUGA = "1";
/*      */   public static final String MESSAGE_TYPE_INFO_GUGA = "9";
/*      */   public static final String PAYMENT_CHECK = "00";
/*      */   public static final String PAYMENT_VENTA_MONEDERO = "2";
/*      */   public static final String TRANSACTION_DILISA = "8";
/*      */   public static final String TRANSACTION_TARJETA_EXTERNA = "10";
/*      */   public static final String TRANSACTION_LPC = "11";
/*      */   public static final String TRANSACTION_AMEX_ENCRIPT = "14";
/*      */   public static final String TRANSACTION_VENTA_EMPLEADO = "15";
/*      */   public static final String TRANSACTION_CONSULTA_NIP = "16";
/*      */   public static final String TRANSACTION_CARGA_LLAVES_ENCRIPTAR_NIP = "19";
/*      */   public static final String TRANSACTION_REGALO_ABIERTO = "20";
/*      */   public static final String TRASPASO_MONEDERO = "22";
/*      */   public static final String PAYMENT_VENTA_MONEDERO_ROBUSTECIDO = "23";
/*      */   public static final String TRASPASO_MONEDERO_ROBUSTECIDO = "24";
/*      */   public static final String ABONO_MONEDERO_ROBUSTECIDO = "25";
/*      */   public static final String PAYMENT_DEV_MONEDERO_ROBUSTECIDO = "26";
/*      */   public static final String TRANSACTION_PAYMENT_DILISA = "28";
/*      */   public static final String TRANSACTION_PAYMENT_LPC = "29";
/*      */   public static final String PAYMENT_DEV_MONEDERO = "32";
/*      */   public static final String PAYMENT_VENTA_MONEDERO_ROBUSTECIDO_DILISA_LPC = "33";
/*      */   public static final String TRASPASO_MONEDERO_ROBUSTECIDO_DILISA_LPC = "34";
/*      */   public static final String ABONO_MONEDERO_ROBUSTECIDO_DILISA_LPC = "35";
/*      */   public static final String PAYMENT_DEV_MONEDERO_ROBUSTECIDO_DILISA_LPC = "36";
/*      */   public static final String PAYMENT_DEV_DILISA = "38";
/*      */   public static final String PAYMENT_DEV_LPC = "39";
/*      */   public static final String TRANSACTION_BANK_CORRESPONDENT = "54";
/*      */   public static final String ABONO_MONEDERO = "52";
/*      */   public static final String TRANSACTION_CODI = "56";
/*      */   public static final String EMV_SALE = "60";
/*      */   public static final String PUNTOS_MASTER_CARD_FIDELITY = "61";
/*      */   public static final String EMV_FORCE_KEY = "69";
/*      */   public static final String TRANSACTION_VENTA_OPTICA = "72";
/*      */   public static final String TRANSACTION_CONFIRMACION_VENTA_OPTICA = "73";
/*      */   public static final String TRANSACTION_DEVOLUCION_OPTICA = "74";
/*      */   public static final String TRANSACTION_CONFIRMACION_DEVOLUCION_OPTICA = "75";
/*      */   public static final String TRANSACTION_CANCELACION_VENTA_OPTICA = "76";
/*      */   public static final String TRANSACTION_CANCELACION_DEVOLUCION_OPTICA = "77";
/*      */   public static final String TRANSACTION_PAQUETERIA = "84";
/*      */   public static final String TRANSACTION_TIEMPO_AIRE = "86";
/*      */   public static final String TRANSACTION_TARJETA_ITUNES = "87";
/*      */   public static final String TRANSACTION_TARJETA_BIAANI = "88";
/*      */   public static final String TRANSACTION_JUEGO_ABIERTO = "89";
/*      */   public static final String TRANSACTION_MESA_REGALO = "90";
/*      */   public static final String TRANSACTION_CANCELACION_MONEDERO = "92";
/*      */   public static final String TRANSACTION_VENTA_SOMS = "93";
/*      */   public static final String TRANSACTION_VENTA_SOMS_CONFIRMACION = "94";
/*      */   public static final String TRANSACTION_DEVOLUCION_SOMS = "95";
/*      */   public static final String TRANSACTION_DEVOLUCION_SOMS_CONFIRMACION = "96";
/*      */   public static final String TRANSACTION_CANCELACION_SOMS = "97";
/*      */   public static final String TRANSACTION_BANK_CORRESPONDENT_STATUS_C = "00";
/*  133 */   protected Logger logger = Logger.getLogger(getClass());
/*      */   
/*      */   protected final String doIt(Context context) {
/*  136 */     return doItMessage(context, new VtolStoreMessage());
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   protected String doItMessage(Context context, VtolStoreMessage vtolStoreMessage) {
/*  147 */     (new ContextAssertions(context)).optional("terminalOptions", TerminalLiverpoolOptions.class)
/*  148 */       .optional("transaction", TicketLiverpool.class)
/*  149 */       .optional("terminalCode", String.class);
/*      */     
/*  151 */     ByteArrayOutputStream message = vtolStoreMessage.getMessage();
/*  152 */     vtolStoreMessage.setMessage(message);
/*  153 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*  154 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*      */ 
/*      */     
/*      */     try {
/*  158 */       if (context.get("terminalCode") != null) {
/*  159 */         vtolStoreMessage.setTerminal_no((String)context.get("terminalCode"));
/*  160 */       } else if (ticket != null) {
/*  161 */         vtolStoreMessage.setTerminal_no(ticket.getTerminalCode());
/*      */       } 
/*      */       
/*  164 */       vtolStoreMessage.setTerminal_no(StringUtils.leftPad(vtolStoreMessage.getTerminal_no(), 4, "0"));
/*  165 */       message.write(PackUtil.getPackedValue(vtolStoreMessage.getTerminal_no(), 2, true));
/*      */       
/*  167 */       message.write(vtolStoreMessage.getTipo_mensaje().getBytes("ISO-8859-1"));
/*      */       
/*  169 */       if (vtolStoreMessage.getIndicadores_1() == null)
/*  170 */         vtolStoreMessage.setIndicadores_1(""); 
/*  171 */       vtolStoreMessage.setIndicadores_1(StringUtils.leftPad(vtolStoreMessage.getIndicadores_1(), 6, "0"));
/*      */       
/*  173 */       boolean reverse = context.getBool("rejectedTransaction", false);
/*  174 */       if (reverse && vtolStoreMessage.getCodigo_trasaccion().equals("52")) {
/*  175 */         vtolStoreMessage.setIndicadores_1("000128");
/*      */       }
/*      */       
/*  178 */       message.write(PackUtil.getPackedValue(vtolStoreMessage.getIndicadores_1(), 3, true));
/*      */       
/*  180 */       if (vtolStoreMessage.getCodigo_trasaccion() == null)
/*  181 */         vtolStoreMessage.setCodigo_trasaccion(""); 
/*  182 */       String code = StringUtils.leftPad(vtolStoreMessage.getCodigo_trasaccion(), 2, "0");
/*      */       
/*  184 */       vtolStoreMessage.setConsecutivo_mensaje("0");
/*  185 */       message.write(PackUtil.getPackedValue(vtolStoreMessage.getConsecutivo_mensaje(), 2, true));
/*      */       
/*  187 */       message.write(PackUtil.getPackedValue(code, 1, true));
/*      */       
/*  189 */       if (code.equals("61")) {
/*      */         
/*  191 */         if (vtolStoreMessage.getQualification() == null)
/*  192 */           vtolStoreMessage.setQualification(""); 
/*  193 */         vtolStoreMessage.setQualification(StringUtils.leftPad(vtolStoreMessage.getQualification(), 2, "0"));
/*  194 */         message.write(PackUtil.getPackedValue(vtolStoreMessage.getQualification(), 1, true));
/*      */       } 
/*      */       
/*  197 */       int eventType = 0;
/*      */       
/*  199 */       if (ticket != null && ticket.getEventType() != null) {
/*  200 */         eventType = ticket.getEventType().intValue();
/*      */       }
/*      */ 
/*      */       
/*  204 */       if (code.equals("84") && (eventType == 50 || eventType == 51 || eventType == 52) && ticket != null && ticket
/*  205 */         .getAdditionalSubType() != null && ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_CENTRO_DISENO_INTERIORES)) {
/*  206 */         byte[] tmp = (byte[])vtolStoreMessage.getInfo_gral_t2().clone();
/*  207 */         tmp[0] = 70;
/*  208 */         vtolStoreMessage.setInfo_gral_t2(tmp);
/*      */       } 
/*      */       
/*  211 */       if (vtolStoreMessage.getCodigo_trasaccion().equalsIgnoreCase("60") || vtolStoreMessage
/*  212 */         .getCodigo_trasaccion().equalsIgnoreCase("69")) {
/*  213 */         message.write(armaMensaje60(context, ticket, vtolStoreMessage));
/*  214 */         message.write(StringUtils.rightPad("", 1024 - message.size(), 'ÿ')
/*  215 */             .getBytes("ISO-8859-1"));
/*      */       } else {
/*  217 */         if (vtolStoreMessage.getStatusC() == null)
/*  218 */           vtolStoreMessage.setStatusC(""); 
/*  219 */         vtolStoreMessage.setStatusC(StringUtils.leftPad(vtolStoreMessage.getStatusC(), 2, "0"));
/*  220 */         message.write(PackUtil.getPackedValue(vtolStoreMessage.getStatusC(), 1, true));
/*      */ 
/*      */         
/*  223 */         if (code.equals("19")) {
/*  224 */           if (vtolStoreMessage.getQualification() == null)
/*  225 */             vtolStoreMessage.setQualification(""); 
/*  226 */           vtolStoreMessage.setQualification(StringUtils.leftPad(vtolStoreMessage.getQualification(), 2, "0"));
/*  227 */           message.write(PackUtil.getPackedValue(vtolStoreMessage.getQualification(), 1, true));
/*      */         } 
/*      */         
/*  230 */         if (vtolStoreMessage.getMonto_regular() == null)
/*  231 */           vtolStoreMessage.setMonto_regular(""); 
/*  232 */         if (code.equals("61") || code.equals("56") || code
/*  233 */           .equals("19")) {
/*  234 */           vtolStoreMessage.setMonto_regular(StringUtils.leftPad(vtolStoreMessage.getMonto_regular(), 10, false));
/*  235 */           message.write(PackUtil.getPackedValue(vtolStoreMessage.getMonto_regular().replaceAll("[.]", ""), 5, true));
/*  236 */         } else if (code.equals("54")) {
/*  237 */           vtolStoreMessage.setMonto_regular(StringUtils.leftPad(vtolStoreMessage.getMonto_regular(), 8, false));
/*  238 */           message.write(PackUtil.getPackedValue(vtolStoreMessage.getMonto_regular().replaceAll("[.]", ""), 4, true));
/*      */         } else {
/*  240 */           vtolStoreMessage.setMonto_regular(StringUtils.leftPad(vtolStoreMessage.getMonto_regular(), 8, false));
/*  241 */           message.write(PackUtil.getPackedValue(vtolStoreMessage.getMonto_regular().replaceAll("[.]", ""), 4, true));
/*      */         } 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */         
/*  250 */         if (vtolStoreMessage.getReferencia_ACC_Bytes() != null) {
/*  251 */           message.write(vtolStoreMessage.getReferencia_ACC_Bytes());
/*      */         } else {
/*  253 */           if (vtolStoreMessage.getReferencia_ACC() == null) {
/*  254 */             vtolStoreMessage.setReferencia_ACC("");
/*      */           }
/*  256 */           if (code.equals("61")) {
/*  257 */             vtolStoreMessage
/*  258 */               .setReferencia_ACC(StringUtils.leftPad(vtolStoreMessage.getReferencia_ACC(), 30, " "));
/*  259 */             message.write(PackUtil.getPackedValue(vtolStoreMessage.getReferencia_ACC(), 15, true));
/*  260 */           } else if (code.equals("19")) {
/*  261 */             vtolStoreMessage
/*  262 */               .setReferencia_ACC(StringUtils.rightPad(vtolStoreMessage.getReferencia_ACC(), 18, "0"));
/*      */             
/*  264 */             message.write(vtolStoreMessage.getReferencia_ACC().getBytes("ISO-8859-1"));
/*  265 */           } else if (code.equals("54")) {
/*  266 */             vtolStoreMessage
/*  267 */               .setReferencia_ACC(StringUtils.leftPad(vtolStoreMessage.getReferencia_ACC(), 24, "0"));
/*  268 */             message.write(PackUtil.getPackedValue(vtolStoreMessage.getReferencia_ACC(), 12, true));
/*      */           } else {
/*      */             
/*  271 */             vtolStoreMessage
/*  272 */               .setReferencia_ACC(StringUtils.leftPad(vtolStoreMessage.getReferencia_ACC(), 24, "0"));
/*  273 */             message.write(PackUtil.getPackedValue(vtolStoreMessage.getReferencia_ACC(), 12, true));
/*      */           } 
/*      */         } 
/*  276 */         if (code.equals("19")) {
/*      */           
/*  278 */           if (vtolStoreMessage.getFuturo3() == null)
/*  279 */             vtolStoreMessage.setFuturo3(""); 
/*  280 */           vtolStoreMessage.setFuturo3(StringUtils.leftPad(vtolStoreMessage.getFuturo3(), 10, CharUtils.toString('ÿ')));
/*  281 */           message.write(StringUtils.rightPad(vtolStoreMessage.getFuturo3(), 10, 'ÿ').getBytes("ISO-8859-1"));
/*  282 */           message.write(armaMensaje19(context, ticket, vtolStoreMessage));
/*      */         } else {
/*      */           
/*  285 */           if (code.equals("61")) {
/*  286 */             if (vtolStoreMessage.getFuturo3() == null)
/*  287 */               vtolStoreMessage.setFuturo3(""); 
/*  288 */             vtolStoreMessage.setFuturo3(StringUtils.leftPad(vtolStoreMessage.getFuturo3(), 14, "0"));
/*  289 */             message.write(vtolStoreMessage.getFuturo3().getBytes("ISO-8859-1"));
/*      */             
/*  291 */             if (vtolStoreMessage.getTagsEMV() != null);
/*      */           } 
/*      */ 
/*      */           
/*  295 */           if (vtolStoreMessage.getInfo_gral_terminos() == null) {
/*  296 */             vtolStoreMessage.setInfo_gral_terminos("");
/*      */           }
/*  298 */           vtolStoreMessage
/*  299 */             .setInfo_gral_terminos(StringUtils.leftPad(vtolStoreMessage.getInfo_gral_terminos(), 15, "0"));
/*  300 */           message.write(vtolStoreMessage.getInfo_gral_terminos().getBytes("ISO-8859-1"));
/*      */           
/*  302 */           if (vtolStoreMessage.getInfo_gral_t2() == null) {
/*  303 */             vtolStoreMessage
/*  304 */               .setInfo_gral_t2(PackUtil.getPackedValue(StringUtils.leftPad("", 76, "0"), 38, true));
/*      */           }
/*      */           
/*  307 */           message.write(vtolStoreMessage.getInfo_gral_t2());
/*      */           
/*  309 */           if ((code.equals("94") || code
/*  310 */             .equals("96") || code
/*  311 */             .equals("84")) && vtolStoreMessage
/*  312 */             .getInfo_gral_t2() != null) {
/*  313 */             int relleno = 103;
/*  314 */             if ((vtolStoreMessage.getInfo_gral_t2()).length > 38) {
/*  315 */               relleno = 103 - (vtolStoreMessage.getInfo_gral_t2()).length - 38;
/*      */             }
/*  317 */             vtolStoreMessage.setInfo_gral_t3(StringUtils.leftPad("", relleno, CharUtils.toString('ÿ'))
/*  318 */                 .getBytes("ISO-8859-1"));
/*  319 */             message.write(vtolStoreMessage.getInfo_gral_t3());
/*      */           } else {
/*  321 */             if (vtolStoreMessage.getTrack2() != null) {
/*  322 */               message.write(vtolStoreMessage.getTrack2());
/*      */             }
/*      */             
/*  325 */             if (vtolStoreMessage.getInfo_gral_t3() == null)
/*  326 */               vtolStoreMessage.setInfo_gral_t3(StringUtils.leftPad("", 103, CharUtils.toString('ÿ'))
/*  327 */                   .getBytes("ISO-8859-1")); 
/*  328 */             message.write(vtolStoreMessage.getInfo_gral_t3());
/*      */           } 
/*      */ 
/*      */           
/*  332 */           if (vtolStoreMessage.getCvv2() != null) {
/*  333 */             message.write(
/*  334 */                 PackUtil.getPackedValue(StringUtils.leftPad(vtolStoreMessage.getCvv2(), 4, "0"), 2, true));
/*      */           }
/*      */ 
/*      */           
/*  338 */           if (vtolStoreMessage.getConsecutivo_debito() == null)
/*  339 */             vtolStoreMessage.setConsecutivo_debito(""); 
/*  340 */           vtolStoreMessage
/*  341 */             .setConsecutivo_debito(StringUtils.leftPad(vtolStoreMessage.getConsecutivo_debito(), 2, "0"));
/*  342 */           message.write(PackUtil.getPackedValue(vtolStoreMessage.getConsecutivo_debito(), 1, true));
/*      */           
/*  344 */           if (vtolStoreMessage.getConsecutivo_credito() == null) {
/*  345 */             vtolStoreMessage.setConsecutivo_credito("");
/*      */             
/*  347 */             if (ticket != null && ticket.getTransactionID() != null) {
/*  348 */               vtolStoreMessage
/*  349 */                 .setConsecutivo_credito(ticket.getTransactionID().getTransactionNumber().toString());
/*      */             }
/*      */           } 
/*  352 */           if (ticket != null && ticket.getType() != null && ticket
/*  353 */             .getType().is(TransactionSubtypeLiverpool.CANCEL_TRANSACTION) && 
/*  354 */             ticket.getAdditionalSubType() != null && 
/*  355 */             !ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.CANCEL_SALE_SOMS_LLEVA_DEVUELVE)) {
/*  356 */             vtolStoreMessage.setConsecutivo_credito(ticket.getOriginalTrxNumber());
/*      */           }
/*      */ 
/*      */           
/*  360 */           vtolStoreMessage
/*  361 */             .setConsecutivo_credito(StringUtils.leftPad(vtolStoreMessage.getConsecutivo_credito(), 4, "0"));
/*      */           
/*  363 */           Integer accountTypeMonedero = (Integer)context.get("accountTypeMonedero");
/*  364 */           if (ticket != null && accountTypeMonedero == null) {
/*  365 */             accountTypeMonedero = ticket.getMonederoAccountType();
/*      */           }
/*  367 */           if (Util.isNewFunctionMonedero(storeOptions.isEnabledMonederoRobustecido(), accountTypeMonedero) && 
/*  368 */             isMessageCodeMonederoRobustecido(code)) {
/*  369 */             message.write(PackUtil.getPackedValue(vtolStoreMessage.getConsecutivo_credito(), 4, true));
/*      */           } else {
/*  371 */             message.write(PackUtil.getPackedValue(vtolStoreMessage.getConsecutivo_credito(), 2, true));
/*      */           } 
/*      */ 
/*      */           
/*  375 */           String codeDilisa = StringUtils.leftPad("8", 2, "0");
/*  376 */           if ((code.equalsIgnoreCase(codeDilisa) || code.equalsIgnoreCase("11") || code
/*  377 */             .equalsIgnoreCase("56") || code.equalsIgnoreCase("16")) && vtolStoreMessage
/*  378 */             .getAdditionalInfo() != null) {
/*  379 */             message.write(vtolStoreMessage.getAdditionalInfo().getBytes("ISO-8859-1"));
/*      */           }
/*  381 */           if (vtolStoreMessage.getCodigo_trasaccion().equalsIgnoreCase("11") && vtolStoreMessage
/*  382 */             .getTagsEMVLPC() != null) {
/*  383 */             message.write(vtolStoreMessage.getTagsEMVLPC());
/*      */           }
/*      */         } 
/*      */       } 
/*      */       
/*  388 */       if (vtolStoreMessage.getCodigo_trasaccion().equalsIgnoreCase("14")) {
/*      */ 
/*      */         
/*  391 */         InputMessageLiverpoolDTO inputDTO = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/*  392 */         String pinPadPanSequenceNumber = inputDTO.getSecuence();
/*  393 */         byte[] pinpadTags = inputDTO.getTokensBinExcepcion();
/*      */ 
/*      */         
/*  396 */         message.write(PackUtil.getPackedValue(pinPadPanSequenceNumber, 2, true));
/*      */ 
/*      */ 
/*      */         
/*  400 */         String pinpadTagsString = new String(pinpadTags, "ISO-8859-1");
/*  401 */         pinpadTagsString = StringUtils.rightPad(pinpadTagsString, 255, ' ');
/*  402 */         message.write(pinpadTagsString.getBytes("ISO-8859-1"));
/*      */       } 
/*      */ 
/*      */       
/*  406 */       String vtolStoreCode = getStoreCode(context);
/*  407 */       if (vtolStoreMessage != null && StringUtils.isNotEmpty(vtolStoreCode.replaceAll("0", ""))) {
/*  408 */         vtolStoreCode = "S" + vtolStoreCode;
/*      */       } else {
/*  410 */         vtolStoreCode = "L0000000";
/*      */       } 
/*  412 */       context.put("vtolMessageHasStore", Boolean.FALSE);
/*      */       
/*  414 */       message.write(vtolStoreCode.getBytes("ISO-8859-1"));
/*      */     }
/*  416 */     catch (Exception e) {
/*  417 */       this.logger.error("" + e.getMessage());
/*  418 */       this.logger.error("" + e.getLocalizedMessage());
/*      */       
/*  420 */       throw BcBusinessExceptionFactory.create(51239, e);
/*      */     } 
/*      */ 
/*      */     
/*  424 */     context.put("vtolStoreMessage", message.toByteArray());
/*  425 */     context.put("vtolStoreMessageNumber", 
/*  426 */         Integer.valueOf(vtolStoreMessage.getConsecutivo_mensaje()));
/*      */     
/*  428 */     context.put("vtolConsecutiveNumber", vtolStoreMessage.getConsecutivo_credito());
/*      */ 
/*      */     
/*  431 */     if (context.getBool("vtolStorePrepareEJReverse", false)) {
/*  432 */       Util.prepareReverseForEJ(
/*  433 */           populateReferenciaACC(context, vtolStoreMessage), vtolStoreMessage.getCodigo_trasaccion(), vtolStoreMessage
/*  434 */           .getTipo_mensaje(), context, "paymentReverse");
/*  435 */     } else if (context.getBool("vtolStoreCreateEJReverse", false)) {
/*  436 */       Util.createMessageErrorForEJ(
/*  437 */           populateReferenciaACC(context, vtolStoreMessage), vtolStoreMessage.getCodigo_trasaccion(), vtolStoreMessage
/*  438 */           .getTipo_mensaje(), context, "paymentReverse");
/*      */     } 
/*  440 */     if (vtolStoreMessage.getCodigo_trasaccion() != null) {
/*  441 */       this.logger.debug("PLAN CODE : " + vtolStoreMessage.getCodigo_trasaccion());
/*      */     }
/*  443 */     return null;
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   private String populateReferenciaACC(Context context, VtolStoreMessage vtolStoreMessage) {
/*  456 */     InputMessageLiverpoolDTO inputDTO = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/*  457 */     String _referencia_ACC = vtolStoreMessage.getReferencia_ACC();
/*      */     
/*  459 */     if (vtolStoreMessage.getReferencia_ACC() == null && inputDTO != null) {
/*  460 */       _referencia_ACC = inputDTO.getAccount();
/*      */     }
/*      */     
/*  463 */     if (_referencia_ACC != null && vtolStoreMessage.getCodigo_trasaccion() != null && (vtolStoreMessage
/*  464 */       .getCodigo_trasaccion().equals("2") || vtolStoreMessage
/*  465 */       .getCodigo_trasaccion().equals("8") || vtolStoreMessage
/*  466 */       .getCodigo_trasaccion().equals("10") || vtolStoreMessage
/*  467 */       .getCodigo_trasaccion().equals("11") || vtolStoreMessage
/*  468 */       .getCodigo_trasaccion().equals("14") || vtolStoreMessage
/*  469 */       .getCodigo_trasaccion().equals("60"))) {
/*  470 */       StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*  471 */       if (storeOptions == null)
/*  472 */         storeOptions = new StoreLiverpoolOptions(); 
/*  473 */       if (!storeOptions.isNotSecureAccount()) {
/*  474 */         _referencia_ACC = CardUtil.mask(_referencia_ACC.replaceFirst("^0+(?!$)", ""), 4, '*');
/*      */       }
/*      */     } 
/*      */     
/*  478 */     return _referencia_ACC;
/*      */   }
/*      */   
/*      */   private byte[] armaMensaje19(Context context, TicketLiverpool ticket, VtolStoreMessage vtolStoreMessage) throws Exception {
/*  482 */     ByteArrayOutputStream message = new ByteArrayOutputStream();
/*      */     
/*  484 */     String idDatosPinPad = context.getString("idDatosPinpad");
/*  485 */     message.write(StringUtils.rightPad(idDatosPinPad.trim(), 3, ' ').getBytes("ISO-8859-1"));
/*      */     
/*  487 */     String indicadorStatus = "00";
/*  488 */     message.write(indicadorStatus.getBytes("ISO-8859-1"));
/*      */     
/*  490 */     String longParamsPinPad = context.getString("longParamsPinPad");
/*  491 */     message.write(PackUtil.getPackedValue(longParamsPinPad, 2, true));
/*      */     
/*  493 */     if (context.get("tokenEW") != null) {
/*  494 */       ByteArrayOutputStream tokenEW = (ByteArrayOutputStream)context.get("tokenEW");
/*  495 */       message.write(tokenEW.toByteArray());
/*      */     } else {
/*  497 */       message.write(StringUtils.rightPad("", 548, ' ').getBytes("ISO-8859-1"));
/*      */     } 
/*      */     
/*  500 */     String tokenEs = context.getString("tokenEs");
/*  501 */     message.write(tokenEs.getBytes("ISO-8859-1"));
/*      */     
/*  503 */     message.write(StringUtils.rightPad(StringUtils.leftPad("", 344, CharUtils.toString('ÿ')), 344, 'ÿ').getBytes("ISO-8859-1"));
/*      */     
/*  505 */     return message.toByteArray();
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   private byte[] armaMensaje60(Context context, TicketLiverpool ticket, VtolStoreMessage vtolStoreMessage) throws Exception {
/*  519 */     DecimalNumber amount = (DecimalNumber)context.get("paymentAmount");
/*  520 */     boolean searchPuntosBancomer = context.getBool("searchPuntosBancomer", false);
/*      */ 
/*      */     
/*  523 */     InputMessageLiverpoolDTO inputDTO = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/*      */ 
/*      */     
/*  526 */     InputMessageLiverpoolDTO inputDTOConfirm = (InputMessageLiverpoolDTO)context.get("cardPaymentConfirmDto");
/*      */     
/*  528 */     Integer planPago = null;
/*      */     
/*  530 */     boolean isEglobalTransaction = false;
/*      */     
/*  532 */     if (ticket != null && ticket.getType().is(TransactionSubtypeLiverpool.CANCEL_TRANSACTION)) {
/*  533 */       isEglobalTransaction = true;
/*      */     }
/*      */     
/*  536 */     if (searchPuntosBancomer) {
/*  537 */       amount = new DecimalNumber(DecimalNumber.ZERO);
/*  538 */     } else if (inputDTO != null && !isEglobalTransaction && inputDTO.getPlan() != null && 
/*  539 */       !inputDTO.getPlan().equalsIgnoreCase("000")) {
/*  540 */       planPago = Integer.valueOf(inputDTO.getPlan());
/*      */     } 
/*      */     
/*  543 */     boolean pinPadReverseForty = context.getBool("cardPaymentPinpadReverseForty", false);
/*      */     
/*  545 */     String installments = "";
/*  546 */     if (inputDTO != null && inputDTO.getInstallments() != null)
/*  547 */       installments = inputDTO.getInstallments().toString(); 
/*  548 */     String plan = "00" + StringUtils.leftPad(installments, 2, '0') + determinePlanEncryp(planPago);
/*      */     
/*  550 */     if (vtolStoreMessage.getCodigo_trasaccion() != null && vtolStoreMessage.getCodigo_trasaccion().equals("69")) {
/*  551 */       plan = "00";
/*      */     }
/*  553 */     byte[] byteAmount = null;
/*      */     try {
/*  555 */       byteAmount = PackUtil.getPackedValue(amount, 5, true);
/*  556 */     } catch (Exception e2) {
/*  557 */       this.logger.error(e2, e2);
/*      */     } 
/*  559 */     byte[] bytePlan = null;
/*      */     try {
/*  561 */       bytePlan = PackUtil.getPackedValue(plan, 3, true);
/*  562 */     } catch (Exception e1) {
/*  563 */       this.logger.error(e1, e1);
/*      */     } 
/*  565 */     byte[] byteTokens = inputDTO.getTokens();
/*      */     
/*  567 */     String indicadorStatus = "00";
/*  568 */     String character = CharUtils.toString('ÿ');
/*  569 */     if (byteTokens != null) {
/*      */       
/*  571 */       if (searchPuntosBancomer)
/*      */       {
/*  573 */         byteTokens = replace9F02(new String(byteTokens, "ISO-8859-1")).getBytes("ISO-8859-1");
/*      */       }
/*      */       
/*  576 */       String entryMode = PinpadUtil.getTLVEncryption(new byte[] { -63 }, new byte[] { -31 }, new String(byteTokens, "ISO-8859-1"));
/*      */       
/*  578 */       if (entryMode.length() > 0 && entryMode.startsWith("023035")) {
/*  579 */         indicadorStatus = "10";
/*      */       }
/*      */     } else {
/*  582 */       byteTokens = (new ByteArrayOutputStream()).toByteArray();
/*      */     } 
/*      */ 
/*      */     
/*  586 */     ByteArrayOutputStream message = new ByteArrayOutputStream();
/*  587 */     message.write(0);
/*      */ 
/*      */ 
/*      */     
/*  591 */     if (ticket != null && ticket.getType().is(TransactionSubtypeLiverpool.RETURN)) {
/*  592 */       indicadorStatus = "00";
/*  593 */       if (pinPadReverseForty || (inputDTOConfirm != null && inputDTOConfirm
/*  594 */         .isTimeOut())) {
/*  595 */         indicadorStatus = "02";
/*      */       
/*      */       }
/*      */     
/*      */     }
/*  600 */     else if (inputDTOConfirm != null && inputDTOConfirm.isTimeOut()) {
/*  601 */       indicadorStatus = "22";
/*  602 */     } else if (pinPadReverseForty) {
/*  603 */       indicadorStatus = "2" + StringUtils.right(indicadorStatus, 1);
/*      */     } 
/*      */ 
/*      */ 
/*      */     
/*      */     try {
/*  609 */       message.write(PackUtil.getPackedValue(indicadorStatus, 1, true));
/*  610 */     } catch (Exception e) {
/*  611 */       this.logger.error(e, e);
/*      */     } 
/*      */     
/*  614 */     String aut = null;
/*  615 */     String monto = null;
/*  616 */     String rrn = null;
/*  617 */     boolean isRefundProsa = context.getBoolean("isRefundProsa", Boolean.FALSE).booleanValue();
/*  618 */     if (isRefundProsa) {
/*  619 */       TransactionDevProsa transactionDevProsa = (TransactionDevProsa)context.get("getInfoTransaction");
/*  620 */       if (transactionDevProsa == null) {
/*  621 */         transactionDevProsa = new TransactionDevProsa();
/*  622 */         transactionDevProsa.setAutorization("0");
/*  623 */         transactionDevProsa.setMonto("0");
/*  624 */         transactionDevProsa.setRrn(" ");
/*  625 */         this.logger.debug("transactionDevProsa igual a null, se rellena para enviar");
/*      */       } 
/*      */ 
/*      */       
/*  629 */       int punto = transactionDevProsa.getMonto().indexOf(".");
/*  630 */       if (punto > 0) {
/*  631 */         String parteEntera = transactionDevProsa.getMonto().substring(0, punto);
/*  632 */         String parteDecimal = transactionDevProsa.getMonto().substring(punto + 1, transactionDevProsa.getMonto().length());
/*  633 */         parteDecimal = StringUtils.rightPad(parteDecimal, 2, "0");
/*  634 */         transactionDevProsa.setMonto(parteEntera + parteDecimal);
/*      */       } 
/*      */ 
/*      */       
/*  638 */       this.logger.debug("transactionDevProsa ajustado aut:" + transactionDevProsa.getAutorization() + " monto:" + transactionDevProsa.getMonto() + " rrn:" + transactionDevProsa.getRrn());
/*      */       
/*  640 */       if (transactionDevProsa.getAutorization() == null) transactionDevProsa.setAutorization("0"); 
/*  641 */       if (transactionDevProsa.getMonto() == null) transactionDevProsa.setMonto("0"); 
/*  642 */       if (transactionDevProsa.getRrn() == null) transactionDevProsa.setRrn("");
/*      */       
/*  644 */       aut = StringUtils.leftPad(transactionDevProsa.getAutorization(), 6, "0");
/*  645 */       monto = StringUtils.leftPad(transactionDevProsa.getMonto(), 12, "0") + "00";
/*  646 */       rrn = StringUtils.rightPad(transactionDevProsa.getRrn(), 15, " ");
/*      */     } 
/*      */     
/*  649 */     message.write(byteAmount);
/*  650 */     if (!isRefundProsa) {
/*  651 */       message.write(StringUtils.rightPad("", 15, character).getBytes("ISO-8859-1"));
/*      */     } else {
/*  653 */       message.write(rrn.getBytes("ISO-8859-1"));
/*      */     } 
/*      */     
/*  656 */     message.write(bytePlan);
/*  657 */     if (!isRefundProsa) {
/*  658 */       aut = StringUtils.leftPad("0", 20, "0");
/*  659 */       message.write(PackUtil.getPackedValue(aut, 10, true));
/*      */     } else {
/*  661 */       message.write(PackUtil.getPackedValue(aut, 3, true));
/*  662 */       message.write(PackUtil.getPackedValue(monto, 7, true));
/*      */     } 
/*      */     
/*  665 */     if (vtolStoreMessage.getCodigo_trasaccion().equalsIgnoreCase("69")) {
/*  666 */       byte[] header = { 90, 49, 48, 48, 48 };
/*  667 */       boolean empiezaConHeader = (byteTokens[0] == header[0] && byteTokens[1] == header[1] && byteTokens[2] == header[2] && byteTokens[3] == header[3]);
/*  668 */       if (!empiezaConHeader) {
/*  669 */         message.write(header);
/*  670 */         String hex = StringUtils.right("0000" + Integer.toHexString(byteTokens.length), 4);
/*  671 */         message.write(PinpadUtil.hexToChar(hex).getBytes());
/*      */       } 
/*      */     } 
/*  674 */     message.write(byteTokens);
/*  675 */     message.write(StringUtils.rightPad("", 9, character).getBytes("ISO-8859-1"));
/*  676 */     return message.toByteArray();
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   private String determinePlanEncryp(Integer planId) {
/*  687 */     String plan = "00";
/*  688 */     if (planId == null) {
/*  689 */       return plan;
/*      */     }
/*  691 */     switch (planId.intValue()) {
/*      */       case 0:
/*  693 */         plan = "05"; break;
/*      */       case 9:
/*      */       case 400:
/*  696 */         plan = "03";
/*      */         break;
/*      */       case 500:
/*  699 */         plan = "05";
/*      */         break;
/*      */       case 700:
/*  702 */         plan = "07";
/*      */         break;
/*      */     } 
/*  705 */     return plan;
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   private String replace9F02(String response) throws UnsupportedEncodingException {
/*  716 */     String responseReplaced = response;
/*  717 */     byte[] tlv = { -97, 2 };
/*  718 */     int offsetFrom = response.indexOf(new String(tlv, "ISO-8859-1"));
/*      */     
/*  720 */     if (offsetFrom > 0) {
/*  721 */       int long9F02 = response.charAt(offsetFrom + 2);
/*  722 */       if (long9F02 > 0) {
/*  723 */         byte[] cadByte9F02 = new byte[long9F02];
/*  724 */         for (int i = 0; i < long9F02; i++) {
/*  725 */           cadByte9F02[i] = 0;
/*      */         }
/*  727 */         String cad9F02 = new String(cadByte9F02);
/*      */         
/*  729 */         responseReplaced = response.substring(0, offsetFrom + 3) + cad9F02 + response.substring(offsetFrom + 3 + long9F02);
/*      */       } 
/*      */     } 
/*      */     
/*  733 */     this.logger.debug("replace9F02, response:" + response + " responseReplaced:" + responseReplaced);
/*  734 */     return responseReplaced;
/*      */   }
/*      */   
/*      */   protected byte[] parseTrack2(byte[] track2) {
/*  738 */     byte[] returnArray = null;
/*      */     
/*      */     try {
/*  741 */       if (track2 == null) {
/*  742 */         track2 = new byte[0];
/*      */       }
/*  744 */       if (track2.length > 0) {
/*  745 */         returnArray = new byte[track2.length + 1];
/*  746 */         returnArray[0] = Util.getByteLenghtByTrack(track2);
/*  747 */         track2 = Util.parseTrackBCD(track2);
/*  748 */         System.arraycopy(track2, 0, returnArray, 1, track2.length);
/*      */ 
/*      */         
/*  751 */         returnArray = StringUtils.rightPad(new String(returnArray, "ISO-8859-1"), 38, false).getBytes("ISO-8859-1");
/*      */       }
/*      */       else {
/*      */         
/*  755 */         returnArray = StringUtils.rightPad(new String(track2, "ISO-8859-1"), 38, false).getBytes("ISO-8859-1");
/*      */       } 
/*  757 */     } catch (UnsupportedEncodingException e) {
/*  758 */       this.logger.error("Se ha producido un error al intentar crear el mensaje para el pago: " + e, e);
/*      */     } 
/*  760 */     return returnArray;
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   protected String determinePlanInstallmentLPCDilisa(String prefix, Integer planId, Integer installments) {
/*  772 */     String plan = planId.toString();
/*      */     
/*  774 */     String installmentsString = "";
/*  775 */     if (installments != null) {
/*  776 */       installmentsString = installments.toString();
/*      */     }
/*      */     
/*  779 */     if (prefix != null && prefix.equals("97")) {
/*  780 */       plan = plan + StringUtils.leftPad(installmentsString, 3, "0");
/*      */     } else {
/*  782 */       plan = plan + StringUtils.leftPad(installmentsString, 2, "0");
/*      */     } 
/*      */     
/*  785 */     return plan;
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   public String createAdditionalInfoGral2(String campoDe38, TicketLiverpool ticket, VtolStoreMessage vtolStoreMessage, Context context) {
/*  799 */     if (vtolStoreMessage.getCodigo_trasaccion().equals("23") || vtolStoreMessage
/*  800 */       .getCodigo_trasaccion().equals("24") || vtolStoreMessage
/*  801 */       .getCodigo_trasaccion().equals("25") || vtolStoreMessage
/*  802 */       .getCodigo_trasaccion().equals("26") || vtolStoreMessage
/*  803 */       .getCodigo_trasaccion().equals("33") || vtolStoreMessage
/*  804 */       .getCodigo_trasaccion().equals("35") || vtolStoreMessage
/*  805 */       .getCodigo_trasaccion().equals("34") || vtolStoreMessage
/*  806 */       .getCodigo_trasaccion().equals("36") || vtolStoreMessage
/*  807 */       .getCodigo_trasaccion().equals("52")) {
/*      */       
/*  809 */       EntryMethodData inputType = (EntryMethodData)context.get("entryMethod");
/*      */       
/*  811 */       String strInputType = "";
/*      */       
/*  813 */       if (inputType != null) {
/*  814 */         strInputType = getEntryMethod(inputType.toString());
/*  815 */       } else if (ticket != null && ticket.getMonederoInputType() != null) {
/*  816 */         strInputType = getEntryMethod(ticket.getMonederoInputType());
/*      */       } 
/*      */       
/*  819 */       String accountTypeMonedero = "";
/*      */       
/*  821 */       if (context.get("accountTypeMonedero") != null) {
/*  822 */         accountTypeMonedero = ((Integer)context.get("accountTypeMonedero")).toString();
/*  823 */       } else if (ticket != null && ticket.getMonederoAccountType() != null) {
/*  824 */         accountTypeMonedero = ticket.getMonederoAccountType().toString();
/*      */       } 
/*      */       
/*  827 */       if (accountTypeMonedero.equals("")) {
/*  828 */         strInputType = "";
/*      */       }
/*      */       
/*  831 */       campoDe38 = campoDe38 + StringUtils.leftPad(strInputType, 2, "0");
/*      */       
/*  833 */       campoDe38 = campoDe38 + StringUtils.leftPad(accountTypeMonedero, 2, "0");
/*      */     } 
/*      */     
/*  836 */     return campoDe38;
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   private String getEntryMethod(String inputType) {
/*  848 */     String _inputType = "";
/*      */     
/*  850 */     if (inputType != null) {
/*  851 */       if (inputType.equals(EntryMethodData.SYS.toString())) {
/*  852 */         _inputType = "0";
/*      */       }
/*  854 */       else if (inputType.equals(EntryMethodData.KYD.toString())) {
/*  855 */         _inputType = "1";
/*      */       }
/*  857 */       else if (inputType.equals(EntryMethodData.SCNR.toString())) {
/*  858 */         _inputType = "3";
/*      */       }
/*  860 */       else if (inputType.equals(EntryMethodData.MSR.toString())) {
/*  861 */         _inputType = "4";
/*      */       }
/*  863 */       else if (inputType.equals(EntryMethodData.PPAD.toString())) {
/*  864 */         _inputType = "5";
/*      */       } 
/*      */     }
/*      */ 
/*      */     
/*  869 */     return _inputType;
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   public byte[] populateTrack2(InputMessageLiverpoolDTO inputDTO) {
/*  881 */     byte[] infoT2 = null;
/*  882 */     byte[] track2byte = "".getBytes();
/*      */     
/*      */     try {
/*  885 */       if (inputDTO != null && inputDTO.getTrack2() != null) {
/*  886 */         String track2 = new String(inputDTO.getTrack2(), "ISO-8859-1");
/*  887 */         int ind = track2.indexOf("=");
/*  888 */         if (ind > 0) {
/*  889 */           track2byte = inputDTO.getTrack2();
/*      */         } else {
/*  891 */           track2byte = inputDTO.getTrack2BinExcepcion();
/*      */         } 
/*  893 */         if (track2byte != null) {
/*  894 */           infoT2 = parseTrack2(track2byte);
/*      */         }
/*      */       } 
/*  897 */     } catch (UnsupportedEncodingException e) {
/*  898 */       this.logger.error(e, e);
/*      */     } 
/*      */     
/*  901 */     return infoT2;
/*      */   }
/*      */   
/*      */   protected byte[] parseTrack1(InputMessageLiverpoolDTO inputDTO) throws UnsupportedEncodingException {
/*  905 */     byte[] response = null;
/*  906 */     if (inputDTO.getTrack1() != null) {
/*  907 */       byte[] track1 = inputDTO.getTrack1();
/*  908 */       track1 = Util.parseTrackBCD(track1);
/*  909 */       response = new byte[track1.length + 1];
/*  910 */       response[0] = Util.getByteLenghtByTrack(track1);
/*  911 */       System.arraycopy(track1, 0, response, 1, track1.length);
/*      */ 
/*      */ 
/*      */       
/*      */       try {
/*  916 */         response = StringUtils.rightPad(new String(response, "ISO-8859-1"), 103, 'ÿ').getBytes("ISO-8859-1");
/*  917 */       } catch (UnsupportedEncodingException e) {
/*  918 */         this.logger.error(e);
/*      */       } 
/*      */     } 
/*      */ 
/*      */     
/*  923 */     return response;
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   protected byte[] createItemList(List items, String transactionType, TicketLiverpool ticketLiverpool, int remanentItemsSize, TransactionSubtype subtype) throws Exception {
/*  940 */     ByteArrayOutputStream result = new ByteArrayOutputStream();
/*      */     
/*  942 */     int itemSize = 10;
/*      */     
/*  944 */     if (items != null && items.size() > 0) {
/*  945 */       int size = 0;
/*  946 */       if (subtype != null && subtype.is(TransactionSubtypeLiverpool.SALE_OPTICA)) {
/*  947 */         size = items.size();
/*      */       }
/*  949 */       result.write(PackUtil.getPackedValue(String.valueOf(size), 1, false));
/*      */       
/*  951 */       if (transactionType.equals("0")) {
/*      */         
/*  953 */         remanentItemsSize -= items.size() * itemSize;
/*      */ 
/*      */         
/*  956 */         for (Iterator iterator = items.iterator(); iterator.hasNext(); ) {
/*  957 */           ItemTicketLiverpool item = iterator.next();
/*      */           
/*  959 */           String code = StringUtils.leftPad(item.getItem().getInternalCode(), 10, "0");
/*  960 */           result.write(PackUtil.getPackedValue(String.valueOf(code), 5, true));
/*  961 */           result.write(PackUtil.getPackedValue(item
/*  962 */                 .getPricePurchaseOrder(ticketLiverpool, true).toString().replaceAll("[.|,]", ""), 5, true));
/*      */         } 
/*      */       } 
/*      */     } 
/*      */ 
/*      */ 
/*      */     
/*  969 */     for (int i = 0; i < remanentItemsSize; i++) {
/*  970 */       result.write(0);
/*      */     }
/*  972 */     return result.toByteArray();
/*      */   }
/*      */ 
/*      */   
/*      */   protected boolean isMessageCodeMonederoRobustecido(String code) {
/*  977 */     if (code.equalsIgnoreCase("23") || code
/*  978 */       .equalsIgnoreCase("24") || code
/*  979 */       .equalsIgnoreCase("25") || code
/*  980 */       .equalsIgnoreCase("33") || code
/*  981 */       .equalsIgnoreCase("34") || code
/*  982 */       .equalsIgnoreCase("35") || code
/*  983 */       .equalsIgnoreCase("36") || code
/*  984 */       .equalsIgnoreCase("26")) {
/*  985 */       return true;
/*      */     }
/*  987 */     return false;
/*      */   }
/*      */   
/*      */   protected String populateReferencia(Context context, InputMessageLiverpoolDTO inputDTO, TicketLiverpool ticket, boolean isDilisa) {
/*  991 */     String account = inputDTO.getAccount();
/*      */     
/*  993 */     StoreLiverpoolOptions slo = (StoreLiverpoolOptions)context.get("storeOptions");
/*      */     
/*  995 */     if (account == null) {
/*  996 */       account = "";
/*      */     }
/*  998 */     ITerminalDAO terminalDao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/*      */     
/* 1000 */     boolean isEWallet = (context.getBool("isEWallet", false) && slo.isElectronicWallet());
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */     
/* 1007 */     if (Util.excludeFirstPurchaseDiscount(context, terminalDao, ticket)) {
/* 1008 */       account = StringUtils.leftPad(account, 22, "0");
/*      */ 
/*      */       
/* 1011 */       if (isDilisa) {
/* 1012 */         account = "10" + account;
/*      */       } else {
/* 1014 */         account = "01" + account;
/*      */       } 
/* 1016 */     } else if (isEWallet) {
/* 1017 */       if (ticket.isEmployeeTransaction()) {
/* 1018 */         account = StringUtils.leftPad(account, 22, "0");
/*      */ 
/*      */         
/* 1021 */         if (isDilisa) {
/* 1022 */           account = "10" + account;
/*      */         } else {
/* 1024 */           account = "01" + account;
/*      */         } 
/*      */       } else {
/* 1027 */         account = StringUtils.leftPad("", 24, "0");
/*      */       } 
/*      */     } 
/*      */     
/* 1031 */     if (inputDTO.isDilisaVoucher()) {
/* 1032 */       if (ticket.isEmployeeTransaction()) {
/* 1033 */         account = StringUtils.left(account, 2) + inputDTO.getDilisaVoucherAccount();
/*      */       } else {
/* 1035 */         account = inputDTO.getDilisaVoucherAccount();
/*      */         
/* 1037 */         if (Util.excludeFirstPurchaseDiscount(context, terminalDao, ticket)) {
/*      */ 
/*      */ 
/*      */           
/* 1041 */           if (account.length() == 22) {
/* 1042 */             account = "01" + account;
/*      */           
/*      */           }
/* 1045 */           else if (account.length() == 23) {
/* 1046 */             account = "1" + account;
/*      */           
/*      */           }
/*      */ 
/*      */         
/*      */         }
/* 1052 */         else if (account.length() == 22) {
/* 1053 */           account = "00" + account;
/*      */         
/*      */         }
/* 1056 */         else if (account.length() == 23) {
/* 1057 */           account = "0" + account;
/*      */         } 
/*      */       } 
/*      */     }
/*      */ 
/*      */ 
/*      */     
/* 1064 */     String cardType = (String)context.get("cardPaymentCardType");
/* 1065 */     if (cardType != null && cardType.equals("VALE_SUBURBIA") && ticket
/* 1066 */       .getAdditionalSubType().is(TransactionSubtypeLiverpool.RETURN) && 
/* 1067 */       account.length() != 16) {
/* 1068 */       account = account.substring(6);
/*      */     }
/*      */     
/* 1071 */     return account;
/*      */   }
/*      */ 
/*      */   
/*      */   protected byte[] generateInfoGralT3eWallet(Context context, String code) throws Exception {
/* 1076 */     boolean reverse = context.getBool("rejectedTransaction", false);
/* 1077 */     if (reverse && code.equalsIgnoreCase("52")) {
/* 1078 */       ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream(103);
/* 1079 */       byteArrayOutputStream.write(StringUtils.leftPad("", 103, CharUtils.toString('ÿ')).getBytes("ISO-8859-1"));
/* 1080 */       return byteArrayOutputStream.toByteArray();
/*      */     } 
/*      */     
/* 1083 */     ByteArrayOutputStream _response = new ByteArrayOutputStream(38);
/*      */     
/* 1085 */     String profileAtgEWallet = (String)context.get("profileAtgEWallet");
/* 1086 */     profileAtgEWallet = StringUtils.leftPad(profileAtgEWallet, 12, "0");
/* 1087 */     this.logger.debug("profileAtgEWallet:" + profileAtgEWallet);
/* 1088 */     _response.write(PackUtil.getPackedValue(profileAtgEWallet, 6, true));
/*      */     
/* 1090 */     int sizeF = 85;
/*      */     
/* 1092 */     String idTokenEWallet = (String)context.get("idTokenEWallet");
/* 1093 */     code = code.replaceFirst("^0*", "");
/* 1094 */     this.logger.debug("code:" + code);
/*      */     
/* 1096 */     if (code.equalsIgnoreCase("2") || code.equalsIgnoreCase("52") || code
/* 1097 */       .equalsIgnoreCase("32") || code.equalsIgnoreCase("22")) {
/* 1098 */       idTokenEWallet = StringUtils.leftPad(idTokenEWallet, 14, "0");
/* 1099 */       _response.write(PackUtil.getPackedValue(idTokenEWallet, 7, true));
/* 1100 */       sizeF = 86;
/*      */     } else {
/* 1102 */       idTokenEWallet = StringUtils.leftPad(idTokenEWallet, 16, "0");
/* 1103 */       _response.write(PackUtil.getPackedValue(idTokenEWallet, 8, true));
/*      */     } 
/*      */     
/* 1106 */     this.logger.debug("idTokenEWallet:" + idTokenEWallet);
/*      */     
/* 1108 */     String optEWallet = (String)context.get("optEWallet");
/* 1109 */     optEWallet = StringUtils.leftPad(optEWallet, 8, "0");
/* 1110 */     this.logger.debug("optEWallet:" + optEWallet);
/* 1111 */     _response.write(PackUtil.getPackedValue(optEWallet, 4, true));
/*      */     
/* 1113 */     _response.write(StringUtils.leftPad("", sizeF, CharUtils.toString('ÿ')).getBytes("ISO-8859-1"));
/* 1114 */     return _response.toByteArray();
/*      */   }
/*      */ 
/*      */   
/*      */   protected String evaluateDeptoSobregiro(TicketLiverpool ticket) {
/* 1119 */     if (ticket == null || ticket.getItems().size() == 0) {
/* 1120 */       return StringUtils.leftPad("", 6, "0");
/*      */     }
/* 1122 */     List items = ticket.getItems();
/* 1123 */     String deptoSobregiro = "000";
/* 1124 */     DecimalNumber mayorValor = DecimalNumber.ZERO;
/* 1125 */     Iterator i = items.iterator();
/* 1126 */     while (i.hasNext()) {
/* 1127 */       ItemTicket itemTicket = i.next();
/*      */ 
/*      */       
/* 1130 */       if (itemTicket != null && !itemTicket.isVoidFlag() && !itemTicket.isVoiding() && ((ItemTicketLiverpool)itemTicket)
/* 1131 */         .getAnnulledBy() == null && itemTicket
/* 1132 */         .getOriginalExtendedPrice() != null && mayorValor != null && itemTicket
/* 1133 */         .getOriginalExtendedPrice().greater(mayorValor)) {
/* 1134 */         deptoSobregiro = itemTicket.getMerchandiseHierarchy();
/* 1135 */         mayorValor = itemTicket.getOriginalExtendedPrice();
/*      */       } 
/*      */     } 
/*      */     
/* 1139 */     deptoSobregiro = StringUtils.leftPad(deptoSobregiro, 6, "0");
/* 1140 */     return deptoSobregiro;
/*      */   }
/*      */ 
/*      */ 
/*      */   
/*      */   protected String getSaleItemsPlanConfirmation(Context context) {
/* 1146 */     List itemTicketSubList = (List)context.get("itemsGift");
/*      */     
/* 1148 */     StringBuffer aux = new StringBuffer();
/*      */     
/* 1150 */     for (int i = 0; i < itemTicketSubList.size(); i++) {
/* 1151 */       ItemTicketLiverpool item = itemTicketSubList.get(i);
/*      */       
/* 1153 */       String itemCode = StringUtils.leftPad(StringUtils.right(item.getItem().getInternalCode(), 10), 12, "0");
/*      */       
/* 1155 */       DecimalNumber cantidad = item.getQuantity();
/* 1156 */       String itemCant = StringUtils.leftPad(String.valueOf(cantidad.intValue() * 100), 4, "0");
/* 1157 */       aux.append(itemCode + itemCant);
/*      */     } 
/*      */     
/* 1160 */     return aux.toString();
/*      */   }
/*      */   
/*      */   private String getStoreCode(Context context) {
/* 1164 */     TicketLiverpool ticketLiverpool = (TicketLiverpool)context.get("transaction");
/*      */     
/* 1166 */     String storeCode = "";
/* 1167 */     if (ticketLiverpool != null && ticketLiverpool.getMultiStoreConfig() != null && ticketLiverpool.getMultiStoreConfig().getValueVtol() != null) {
/* 1168 */       storeCode = ticketLiverpool.getMultiStoreConfig().getValueVtol();
/*      */     } else {
/* 1170 */       storeCode = Util.getMultiStore(context);
/*      */     } 
/*      */     
/* 1173 */     if (storeCode != null) {
/* 1174 */       storeCode = storeCode.replaceAll(" ", "");
/*      */     } else {
/* 1176 */       storeCode = "";
/*      */     } 
/*      */     
/* 1179 */     if (storeCode.length() < 7) {
/* 1180 */       storeCode = StringUtils.leftPad(storeCode, 7, "0");
/* 1181 */     } else if (storeCode.length() > 7) {
/* 1182 */       storeCode = storeCode.substring(0, 7);
/*      */     } 
/*      */ 
/*      */     
/* 1186 */     return storeCode;
/*      */   }
/*      */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\GenerateVtolStoreMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */