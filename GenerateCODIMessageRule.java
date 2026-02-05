/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.GenerateVtolStoreMessageRule;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.VtolStoreMessage;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class GenerateCODIMessageRule
/*     */   extends GenerateVtolStoreMessageRule
/*     */ {
/*     */   protected String doItMessage(Context context, VtolStoreMessage vtolStoreMessage) {
/*  20 */     String phoneNumber = (String)context.get("phoneNumber");
/*  21 */     String tipoMensaje = "1";
/*     */     
/*  23 */     boolean acceptCodiQRCode = context.getBool("acceptCodiQRCode", false);
/*  24 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*     */     
/*  26 */     boolean confirmationCodiPayment = (ticket != null && ticket.getCodiOperation() != null);
/*     */     
/*  28 */     boolean trxQR = false;
/*     */     
/*  30 */     if (!confirmationCodiPayment && StringUtils.isEmpty(phoneNumber)) {
/*  31 */       tipoMensaje = "9";
/*  32 */       trxQR = true;
/*  33 */     } else if (!confirmationCodiPayment) {
/*  34 */       tipoMensaje = "8";
/*  35 */     } else if (acceptCodiQRCode) {
/*  36 */       tipoMensaje = "0";
/*  37 */       trxQR = true;
/*     */     } 
/*     */     
/*  40 */     vtolStoreMessage.setTipo_mensaje(tipoMensaje);
/*     */ 
/*     */     
/*  43 */     vtolStoreMessage.setCodigo_trasaccion("56");
/*     */     
/*  45 */     if (ticket != null && ticket.getTransactionID() != null) {
/*  46 */       vtolStoreMessage.setIndicadores_1(ticket.getTransactionID().getTransactionNumber().toString());
/*     */     }
/*     */     
/*  49 */     DecimalNumber amount = (DecimalNumber)context.get("paymentAmount");
/*  50 */     String amountString = "";
/*  51 */     if (amount != null) {
/*  52 */       String cleanImport = amount.newScale().toString().replaceAll("[.|,]", "");
/*  53 */       amountString = StringUtils.leftPad(cleanImport, 10, "0");
/*     */     } 
/*     */ 
/*     */     
/*  57 */     this.logger.debug("amountString:" + amountString);
/*  58 */     vtolStoreMessage.setMonto_regular(amountString);
/*     */     
/*  60 */     vtolStoreMessage.setConsecutivo_debito("");
/*  61 */     vtolStoreMessage.setConsecutivo_credito("");
/*     */     
/*  63 */     vtolStoreMessage.setAdditionalInfo("0000000");
/*     */ 
/*     */ 
/*     */ 
/*     */     
/*  68 */     boolean isReintento = (context.getBool("isReintentoConfirmacionCodi", false) || context.getBool("confirmCodiPayment", false));
/*     */     
/*  70 */     vtolStoreMessage.setStatusC(isReintento ? "01" : "00");
/*     */     
/*  72 */     String phoneNumberField = "";
/*     */ 
/*     */     
/*  75 */     if (StringUtils.isNotEmpty(phoneNumber)) {
/*  76 */       phoneNumberField = phoneNumber;
/*     */     }
/*     */     
/*  79 */     phoneNumberField = StringUtils.rightPad(phoneNumberField, 15, '0');
/*  80 */     this.logger.debug("phoneNumberField:" + phoneNumberField);
/*  81 */     vtolStoreMessage.setInfo_gral_terminos(phoneNumberField);
/*     */ 
/*     */     
/*     */     try {
/*  85 */       vtolStoreMessage.setInfo_gral_t2(createInfoGralT2(context, trxQR, ticket));
/*  86 */     } catch (Exception e) {
/*  87 */       this.logger.error("Error:: " + e, e);
/*     */     } 
/*     */     
/*  90 */     super.doItMessage(context, vtolStoreMessage);
/*  91 */     return null;
/*     */   }
/*     */ 
/*     */   
/*     */   private byte[] createInfoGralT2(Context context, boolean trxQR, TicketLiverpool ticket) throws Exception {
/*  96 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*  97 */     String campoDe38 = "";
/*  98 */     String userName = (String)context.get("userName");
/*  99 */     String vendedor = "";
/* 100 */     if (StringUtils.isNotEmpty(userName)) {
/* 101 */       vendedor = userName;
/*     */     }
/* 103 */     vendedor = StringUtils.leftPad(userName, 10, '0');
/* 104 */     this.logger.debug("vendedor:" + vendedor);
/* 105 */     campoDe38 = campoDe38 + vendedor;
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 110 */     String horario = StringUtils.leftPad(Util.getHorarioCodi(storeOptions), 1, '0');
/* 111 */     this.logger.debug("horario:" + horario);
/* 112 */     campoDe38 = campoDe38 + horario;
/*     */ 
/*     */     
/* 115 */     String entryMode = "010";
/* 116 */     if (trxQR) {
/* 117 */       entryMode = "022";
/*     */     }
/* 119 */     entryMode = StringUtils.leftPad(entryMode, 3, '0');
/* 120 */     this.logger.debug("entryMode:" + entryMode);
/* 121 */     campoDe38 = campoDe38 + entryMode;
/*     */ 
/*     */     
/* 124 */     String pagoCoDi = StringUtils.leftPad(storeOptions.getPaymentCodeCODI(), 2, '0');
/* 125 */     this.logger.debug("pagoCoDi:" + pagoCoDi);
/* 126 */     campoDe38 = campoDe38 + pagoCoDi;
/*     */ 
/*     */ 
/*     */     
/* 130 */     String referenciaCodi = "";
/* 131 */     if (StringUtils.isNotEmpty(context.getString("referenciaCodi"))) {
/* 132 */       referenciaCodi = context.getString("referenciaCodi");
/*     */     }
/*     */     
/* 135 */     if (ticket != null && ticket.getCodiOperation() != null && ticket.getCodiOperation().getFolioBanxico() != null) {
/* 136 */       referenciaCodi = ticket.getCodiOperation().getFolioBanxico();
/*     */     }
/*     */     
/* 139 */     referenciaCodi = StringUtils.leftPad(referenciaCodi, 20, '0');
/* 140 */     this.logger.debug("folioBanxico:" + referenciaCodi);
/* 141 */     campoDe38 = campoDe38 + referenciaCodi;
/*     */     
/* 143 */     campoDe38 = StringUtils.rightPad(campoDe38, 38, "0");
/* 144 */     this.logger.debug("campoDe38:" + campoDe38);
/*     */ 
/*     */     
/* 147 */     return campoDe38.getBytes("ISO-8859-1");
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\GenerateCODIMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */