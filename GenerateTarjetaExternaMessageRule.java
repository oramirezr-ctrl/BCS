/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.representations.EntryMethodData;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.ConstantsLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.GenerateVtolStoreMessageRule;
/*     */ import com.synthesis.bridge.liverpool.bcore.daos.ICardPrefixDAO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.LiverpoolCardPrefix;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.VtolStoreMessage;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionDevProsa;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.PackUtil;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.io.ByteArrayOutputStream;
/*     */ import java.io.UnsupportedEncodingException;
/*     */ import org.apache.commons.lang.CharUtils;
/*     */ import org.apache.commons.lang.StringUtils;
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
/*     */ public class GenerateTarjetaExternaMessageRule
/*     */   extends GenerateVtolStoreMessageRule
/*     */ {
/*     */   protected String doItMessage(Context context, VtolStoreMessage vtolStoreMessage) {
/*  38 */     InputMessageLiverpoolDTO inputDTO = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/*     */     
/*  40 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*     */ 
/*     */     
/*  43 */     byte[] date_exp = ((InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto")).getExpirationDate();
/*     */ 
/*     */ 
/*     */     
/*  47 */     boolean esReverso = context.getBool("cardPaymentNormalReverse", false);
/*  48 */     DecimalNumber amount = (DecimalNumber)context.get("paymentAmount");
/*     */ 
/*     */     
/*  51 */     ICardPrefixDAO cardPrefixDao = (ICardPrefixDAO)DaoFactory.create(ICardPrefixDAO.class);
/*  52 */     EntryMethodData inputype = (EntryMethodData)context.get("entryMethod");
/*     */     
/*  54 */     Boolean isbbvaPonit = (Boolean)context.get("useBBVAPoints");
/*  55 */     Boolean txVoidedFlag = (Boolean)context.get("txVoidFlag");
/*     */     
/*  57 */     if (isbbvaPonit == null && ticket
/*  58 */       .get("useBBVAPoints") != null) {
/*  59 */       isbbvaPonit = (Boolean)ticket.get("useBBVAPoints");
/*     */     }
/*     */     
/*  62 */     if (esReverso) {
/*  63 */       vtolStoreMessage.setTipo_mensaje("4");
/*  64 */       context.put("vtolStoreCreateEJReverse", Boolean.TRUE);
/*     */ 
/*     */       
/*  67 */       if (isbbvaPonit != null && (
/*     */         
/*  69 */         Util.isValidateCardBbva(context, cardPrefixDao, inputype) || (txVoidedFlag != null && Boolean.TRUE
/*     */         
/*  71 */         .equals(txVoidedFlag)))) {
/*  72 */         if (Boolean.TRUE.equals(isbbvaPonit)) {
/*  73 */           vtolStoreMessage.setTipo_mensaje("3");
/*  74 */         } else if (Boolean.FALSE.equals(isbbvaPonit)) {
/*  75 */           vtolStoreMessage.setTipo_mensaje("3");
/*     */         }
/*     */       
/*     */       }
/*     */     }
/*  80 */     else if (ticket != null && ticket.getType().is(TransactionSubtypeLiverpool.RETURN)) {
/*  81 */       vtolStoreMessage.setTipo_mensaje("6");
/*     */     
/*     */     }
/*  84 */     else if (ticket != null && ticket.getType().is(TransactionSubtypeLiverpool.SALE)) {
/*     */       
/*  86 */       vtolStoreMessage.setTipo_mensaje("0");
/*     */ 
/*     */       
/*  89 */       if (isbbvaPonit != null && 
/*  90 */         Util.isValidateCardBbva(context, cardPrefixDao, inputype))
/*     */       {
/*     */         
/*  93 */         if (Boolean.TRUE.equals(isbbvaPonit)) {
/*  94 */           vtolStoreMessage.setTipo_mensaje("9");
/*     */         
/*     */         }
/*  97 */         else if (Boolean.FALSE.equals(isbbvaPonit)) {
/*  98 */           vtolStoreMessage.setTipo_mensaje("1");
/*     */         } 
/*     */       }
/*     */     } else {
/* 102 */       vtolStoreMessage.setTipo_mensaje("0");
/*     */     } 
/*     */     
/* 105 */     vtolStoreMessage.setCodigo_trasaccion("10");
/* 106 */     vtolStoreMessage.setStatusC("00");
/* 107 */     vtolStoreMessage.setMonto_regular(amount.toString());
/* 108 */     vtolStoreMessage.setReferencia_ACC(inputDTO.getAccount());
/* 109 */     vtolStoreMessage.setInfo_gral_terminos(populateInfoGral(esReverso, inputDTO));
/*     */     try {
/* 111 */       vtolStoreMessage.setInfo_gral_t2(populateInfoGralT2(inputDTO));
/* 112 */       LiverpoolCardPrefix prefix = (LiverpoolCardPrefix)context.get("cardPrefix");
/* 113 */       vtolStoreMessage.setInfo_gral_t3(populateInfoGralT3(inputDTO, prefix, esReverso, context));
/* 114 */     } catch (Exception e) {
/* 115 */       this.logger.error("Error:" + e, e);
/*     */     } 
/* 117 */     vtolStoreMessage.setConsecutivo_debito("1");
/*     */     
/* 119 */     super.doItMessage(context, vtolStoreMessage);
/*     */     
/* 121 */     return null;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private byte[] populateInfoGralT3(InputMessageLiverpoolDTO inputDTO, LiverpoolCardPrefix prefix, boolean esReverso, Context context) throws Exception {
/* 131 */     boolean isRefundProsa = context.getBoolean("isRefundProsa", Boolean.FALSE).booleanValue();
/*     */     
/* 133 */     ByteArrayOutputStream result = new ByteArrayOutputStream();
/*     */     
/* 135 */     String infoT3 = new String(parseTrack1(inputDTO, prefix), "ISO-8859-1");
/*     */     
/* 137 */     if (isRefundProsa) {
/* 138 */       TransactionDevProsa transactionDevProsa = (TransactionDevProsa)context.get("getInfoTransaction");
/* 139 */       if (transactionDevProsa == null) {
/* 140 */         transactionDevProsa = new TransactionDevProsa();
/* 141 */         transactionDevProsa.setAutorization("0");
/* 142 */         transactionDevProsa.setMonto("0");
/* 143 */         transactionDevProsa.setRrn(" ");
/*     */       } 
/*     */ 
/*     */       
/* 147 */       int punto = transactionDevProsa.getMonto().indexOf(".");
/* 148 */       if (punto > 0) {
/* 149 */         String parteEntera = transactionDevProsa.getMonto().substring(0, punto);
/* 150 */         String parteDecimal = transactionDevProsa.getMonto().substring(punto + 1, transactionDevProsa.getMonto().length());
/* 151 */         parteDecimal = StringUtils.rightPad(parteDecimal, 2, "0");
/* 152 */         transactionDevProsa.setMonto(parteEntera + parteDecimal);
/*     */       } 
/*     */ 
/*     */       
/* 156 */       if (transactionDevProsa.getAutorization() == null) transactionDevProsa.setAutorization("0"); 
/* 157 */       if (transactionDevProsa.getMonto() == null) transactionDevProsa.setMonto("0"); 
/* 158 */       if (transactionDevProsa.getRrn() == null) transactionDevProsa.setRrn("");
/*     */       
/* 160 */       this.logger.debug("transactionDevProsa ajustado aut:" + transactionDevProsa.getAutorization() + " monto:" + transactionDevProsa.getMonto() + " rrn:" + transactionDevProsa.getRrn());
/*     */       
/* 162 */       String aut = StringUtils.leftPad(transactionDevProsa.getAutorization(), 6, "0");
/* 163 */       String monto = StringUtils.leftPad(transactionDevProsa.getMonto(), 12, "0");
/* 164 */       String rrn = StringUtils.rightPad(transactionDevProsa.getRrn(), 12, " ");
/*     */       
/* 166 */       result.write(PackUtil.getPackedValue(aut, 3, true));
/* 167 */       result.write(PackUtil.getPackedValue(monto, 6, true));
/* 168 */       result.write(rrn.getBytes("ISO-8859-1"));
/*     */       
/* 170 */       infoT3 = StringUtils.right(infoT3, 79);
/*     */     } 
/*     */ 
/*     */     
/* 174 */     String plan = determinePlan(Integer.valueOf(inputDTO.getPlan()));
/* 175 */     if (plan.equals("00") && inputDTO.getInstallments().intValue() > 0 && prefix != null && prefix
/* 176 */       .getBankLiverpool().getId() == 4) {
/* 177 */       plan = "05";
/*     */     }
/*     */     
/* 180 */     infoT3 = infoT3 + new String(PackUtil.getPackedValue(plan, 1, false), "ISO-8859-1");
/* 181 */     result.write(infoT3.getBytes("ISO-8859-1"));
/* 182 */     String cvv2 = "";
/*     */ 
/*     */     
/* 185 */     if (inputDTO.getCvv2() != null) {
/* 186 */       cvv2 = inputDTO.getCvv2();
/*     */     }
/*     */     
/* 189 */     result.write(PackUtil.getPackedValue(cvv2, 2, true));
/*     */     
/* 191 */     return result.toByteArray();
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   protected byte[] parseTrack1(InputMessageLiverpoolDTO inputDTO, LiverpoolCardPrefix prefix) throws UnsupportedEncodingException {
/* 201 */     if (prefix != null && prefix.getBankLiverpool().getId() == 4 && 
/* 202 */       inputDTO.getTrack1() != null) {
/* 203 */       String track1 = new String(inputDTO.getTrack1(), "ISO-8859-1");
/* 204 */       String character1 = CharUtils.toString('ÿ');
/* 205 */       track1 = StringUtils.rightPad(track1, 96, character1);
/* 206 */       String character2 = CharUtils.toString(false);
/* 207 */       track1 = StringUtils.rightPad(track1, 100, character2);
/* 208 */       return StringUtils.rightPad(track1, 96, 'ÿ').getBytes("ISO-8859-1");
/*     */     } 
/*     */     
/* 211 */     return StringUtils.rightPad("", 100, 'ÿ').getBytes("ISO-8859-1");
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private byte[] populateInfoGralT2(InputMessageLiverpoolDTO inputDTO) throws UnsupportedEncodingException {
/* 220 */     return parseTrack2(inputDTO.getTrack2BinExcepcion());
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private String populateInfoGral(boolean esReverso, InputMessageLiverpoolDTO inputDTO) {
/* 231 */     String infoGral = "";
/* 232 */     String expiredDate = "";
/* 233 */     if (!esReverso) {
/* 234 */       if (!StringUtils.isEmpty(inputDTO.getExpiredDate())) {
/* 235 */         expiredDate = inputDTO.getExpiredDate();
/*     */       } else {
/*     */         try {
/* 238 */           if (!StringUtils.isEmpty(inputDTO.getExpiredDate()))
/* 239 */             expiredDate = new String(inputDTO.getExpirationDate(), "ISO-8859-1"); 
/* 240 */         } catch (UnsupportedEncodingException e) {
/* 241 */           this.logger.error("Error:" + e, e);
/*     */         } 
/*     */       } 
/*     */     }
/* 245 */     infoGral = "00000000";
/*     */ 
/*     */     
/* 248 */     String installments = "";
/* 249 */     if (inputDTO.getInstallments() != null) {
/* 250 */       installments = inputDTO.getInstallments().toString();
/*     */     }
/* 252 */     infoGral = infoGral + StringUtils.leftPad(installments, 2, '0');
/*     */ 
/*     */ 
/*     */     
/* 256 */     this.logger.debug("Tarjeta externa input:" + inputDTO.getInputMode());
/*     */     
/* 258 */     if (inputDTO.getInputMode() != null) {
/* 259 */       if (inputDTO.getInputMode().equals(ConstantsLiverpool.PinpadConstant.FALLBACK_BAND)) {
/* 260 */         String input = String.valueOf(ConstantsLiverpool.PinpadConstant.FALLBACK_BAND.intValue());
/* 261 */         input = input.substring(0, 1);
/* 262 */         infoGral = infoGral + input;
/*     */       } 
/* 264 */       if (inputDTO.getInputMode().equals(ConstantsLiverpool.PinpadConstant.CONTACTLESS)) {
/* 265 */         String input = "4";
/* 266 */         infoGral = infoGral + input;
/*     */       } 
/* 268 */       if (inputDTO.getInputMode().equals(ConstantsLiverpool.PinpadConstant.MSR_CONTACTLESS)) {
/* 269 */         String input = "9";
/* 270 */         infoGral = infoGral + input;
/*     */       } 
/*     */     } else {
/* 273 */       infoGral = infoGral + "0";
/*     */     } 
/*     */ 
/*     */     
/* 277 */     infoGral = infoGral + StringUtils.leftPad(expiredDate, 4, '0');
/*     */     
/* 279 */     return infoGral;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private String determinePlan(Integer planId) {
/* 288 */     String plan = "00";
/* 289 */     if (planId == null)
/* 290 */       return plan; 
/* 291 */     switch (planId.intValue()) {
/*     */       case 0:
/* 293 */         plan = "00";
/*     */         break;
/*     */       case 400:
/* 296 */         plan = "03";
/*     */         break;
/*     */       case 500:
/* 299 */         plan = "05";
/*     */         break;
/*     */       case 700:
/* 302 */         plan = "07";
/*     */         break;
/*     */     } 
/* 305 */     return plan;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\GenerateTarjetaExternaMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */