/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*     */ import com.synthesis.bridge.bcore.daos.ITerminalDAO;
/*     */ import com.synthesis.bridge.bcore.entities.PaymentTransaction;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*     */ import com.synthesis.bridge.bcore.i18n.Messages;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.ConstantsLiverpoolModel;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.ConstantsLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.ProcessMessageAbstractRule;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.TerminalTenderConfigLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.ValeData;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.Warning;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.PackUtil;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.text.SimpleDateFormat;
/*     */ import java.util.ArrayList;
/*     */ import java.util.Calendar;
/*     */ import java.util.Date;
/*     */ import java.util.GregorianCalendar;
/*     */ import java.util.Iterator;
/*     */ import java.util.List;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public final class ProcessAbonoMonederoResponseRule
/*     */   extends ProcessMessageAbstractRule
/*     */ {
/*     */   public static final int OLD_MONEDERO_BALANCE = 0;
/*     */   public static final int CURRENT_MONEDERO_BALANCE = 1;
/*     */   static Class array$B;
/*     */   
/*     */   protected String doIt(Context context) {
/*     */     String account;
/*  43 */     (new ContextAssertions(context)).mandatory("transaction", TicketLiverpool.class)
/*  44 */       .optional("vtolStoreResponse", (array$B == null) ? (array$B = class$("[B")) : array$B)
/*  45 */       .optional("accountType", Integer.class)
/*  46 */       .optional("account", String.class)
/*  47 */       .optional("paymentAmount", DecimalNumber.class)
/*  48 */       .optional("paymentAmountMonedero", DecimalNumber.class);
/*     */     
/*  50 */     if (context.get("vtolStoreResponse") == null) {
/*  51 */       logger.debug("ProcessAbonoMonederoResponseRule-VTOL_STORE_RESPONSE null");
/*  52 */       return null;
/*     */     } 
/*     */ 
/*     */     
/*  56 */     byte[] response = (byte[])context.get("vtolStoreResponse");
/*     */ 
/*     */     
/*  59 */     int responseCode = (new Integer(ProcessMessageAbstractRule.getResponseCode(response))).intValue();
/*     */ 
/*     */     
/*  62 */     String responseMessage = ProcessMessageAbstractRule.getResponseValue(response);
/*     */ 
/*     */     
/*  65 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*     */ 
/*     */ 
/*     */     
/*  69 */     if ((context.getBool("isEWallet", false) || context.get("idTokenEWallet") != null) && responseCode == 1) {
/*     */       
/*  71 */       String accountOriginal = getAccountOriginalMED(response);
/*  72 */       account = accountOriginal;
/*  73 */       context.put("account", accountOriginal);
/*  74 */       context.put("idTokenEWallet", accountOriginal);
/*     */     } else {
/*  76 */       account = (String)context.get("account");
/*     */     } 
/*     */     
/*  79 */     boolean isNewVale = true;
/*     */     
/*  81 */     if (responseCode != 1 && responseCode != 9) {
/*  82 */       ProcessMessageAbstractRule.messageErrorResponse(ticket, response, responseMessage, account, context);
/*     */     }
/*     */ 
/*     */     
/*  86 */     if (validateErrorVirtualAccountNumber(ticket, responseMessage, responseCode, context)) {
/*  87 */       return null;
/*     */     }
/*     */ 
/*     */     
/*  91 */     if (responseCode != 1 && responseCode != 9)
/*     */     {
/*  93 */       if (responseCode == 2) {
/*  94 */         evaluateVentaMonederoATG(ticket, responseMessage, context);
/*     */         
/*  96 */         byte[] buffer = new byte[1];
/*  97 */         System.arraycopy(response, 8, buffer, 0, 1);
/*  98 */         String code = PackUtil.getValueUnPack(buffer);
/*     */         
/* 100 */         if (code.equals("52")) {
/* 101 */           List listMessageError = ticket.getListMessageError();
/*     */           
/* 103 */           if (listMessageError != null && listMessageError.size() >= 1) {
/* 104 */             listMessageError.add("*" + code + "*" + Messages.get("liverpool.msj.emision.invalid") + "*");
/*     */           } else {
/* 106 */             listMessageError = new ArrayList();
/* 107 */             listMessageError.add("*" + code + "*" + Messages.get("liverpool.msj.emision.invalid") + "*");
/*     */           } 
/* 109 */           ticket.setListMessageError(listMessageError);
/*     */         } 
/*     */         
/* 112 */         List warningListTest = new ArrayList();
/* 113 */         if (context.get("warningList") != null) {
/* 114 */           warningListTest = (List)context.get("warningList");
/*     */         }
/* 116 */         Warning warningTest = new Warning();
/* 117 */         if (responseMessage == null || responseMessage.trim().equals("")) {
/* 118 */           responseMessage = Messages.get("error.CICS_DIDNT_RECEIVE_MESSAGE");
/*     */         }
/* 120 */         warningTest.setMessage(responseMessage);
/* 121 */         warningListTest.add(warningTest);
/* 122 */         context.put("warningList", warningListTest);
/*     */       } 
/*     */     }
/*     */     
/* 126 */     if (responseCode == 9 || responseCode == 4 || responseCode == 7) {
/* 127 */       if (responseMessage == null || responseMessage.trim().equals("")) {
/* 128 */         responseMessage = Messages.get("error.CICS_DIDNT_RECEIVE_MESSAGE");
/*     */       }
/*     */       
/* 131 */       evaluateVentaMonederoATG(ticket, responseMessage, context);
/*     */       
/* 133 */       List warningListTest = new ArrayList();
/* 134 */       if (context.get("warningList") != null) {
/* 135 */         warningListTest = (List)context.get("warningList");
/*     */       }
/* 137 */       Warning warningTest = new Warning();
/* 138 */       warningTest.setMessage(responseMessage);
/* 139 */       warningListTest.add(warningTest);
/* 140 */       context.put("warningList", warningListTest);
/*     */     } 
/*     */     
/* 143 */     TransactionSubtype additional = ticket.getAdditionalSubType();
/* 144 */     if (responseCode == 2 && (additional
/* 145 */       .is(TransactionSubtypeLiverpool.SALE_MONEDERO) || additional
/* 146 */       .is(TransactionSubtypeLiverpool.SALE_MONEDERO_PROMASS) || additional
/* 147 */       .is(TransactionSubtypeLiverpool.SALE_GIFTS_PLAN))) {
/* 148 */       context.put("rejectedTransaction02", Boolean.TRUE);
/* 149 */       context.put("rejectedTransaction", Boolean.TRUE);
/* 150 */       return null;
/*     */     } 
/*     */     
/* 153 */     Integer accountType = (Integer)context.get("accountType");
/*     */     
/* 155 */     logger.debug("ProcessAbonoMonederoResponseRule-accountType:" + accountType);
/* 156 */     logger.debug("ProcessAbonoMonederoResponseRule-responseCode:" + responseCode);
/*     */     
/* 158 */     if (responseCode == 1 && (accountType == null || !accountType.equals(ConstantsLiverpool.AccountType.VALE))) {
/*     */       
/* 160 */       Integer accountTypeMonedero = (context.get("accountTypeMonedero") != null) ? (Integer)context.get("accountTypeMonedero") : null;
/*     */       
/* 162 */       boolean isMonederovirtual = (accountTypeMonedero != null && accountTypeMonedero.compareTo(ConstantsLiverpool.AccountTypeMonedero.MONEDERO_VIRTUAL) == 0);
/*     */ 
/*     */       
/* 165 */       if (!isMonederovirtual) {
/*     */ 
/*     */         
/* 168 */         String authorizationCode = getAuthorizationCode(response);
/* 169 */         context.put("authorizationCode", authorizationCode);
/* 170 */         ticket.setAbonoMonederoAuthorizationCode(authorizationCode);
/*     */ 
/*     */         
/* 173 */         DecimalNumber saldoAnteriorAbono = (new DecimalNumber(getStringPackedResponseValue(response, 10, 4), 2)).div(DecimalNumber.HUNDRED);
/* 174 */         if (saldoAnteriorAbono != null) {
/* 175 */           context.put("saldoAnterio", saldoAnteriorAbono);
/*     */         }
/* 177 */         ticket.setMonederoElectronicoEmision(account);
/*     */ 
/*     */         
/* 180 */         DecimalNumber saldoAnteriorRedencion = getMonederoBalance(ticket, 0);
/* 181 */         logger.debug("saldoAnteriorRedencion:" + saldoAnteriorRedencion);
/* 182 */         logger.debug("saldoAnteriorAbono:" + saldoAnteriorAbono);
/* 183 */         if (saldoAnteriorRedencion != null) {
/* 184 */           saldoAnteriorAbono = saldoAnteriorRedencion;
/*     */         }
/* 186 */         logger.debug("saldoAnteriorAbono2:" + saldoAnteriorAbono);
/* 187 */         ticket.setValeMonederoOldBalance(saldoAnteriorAbono);
/* 188 */         if (context.get("paymentAmountMonedero") != null) {
/* 189 */           ticket.setMontoMonedero((DecimalNumber)context.get("paymentAmountMonedero"));
/*     */         }
/*     */       } 
/* 192 */     } else if (accountType != null && accountType.equals(ConstantsLiverpool.AccountType.VALE)) {
/* 193 */       DecimalNumber paymentAmount = (DecimalNumber)context.get("paymentAmount");
/* 194 */       account = (String)context.get("account");
/* 195 */       ValeData valeData = new ValeData();
/*     */       
/* 197 */       String vale = "";
/* 198 */       String dv2 = Util.getDigitoValeMonto(paymentAmount, account);
/*     */ 
/*     */       
/* 201 */       if (account.length() == 13 || account.length() == 17 || account.length() == 21) {
/* 202 */         valeData.setDv2(dv2);
/* 203 */         account = account + dv2;
/*     */       } 
/*     */       
/* 206 */       vale = account;
/*     */       
/* 208 */       context.put("account", vale);
/*     */       
/* 210 */       SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
/* 211 */       Calendar calendar = GregorianCalendar.getInstance();
/* 212 */       calendar.set(1, calendar.get(1) + 1);
/* 213 */       Date date = calendar.getTime();
/*     */       
/* 215 */       String amount = paymentAmount.toString();
/* 216 */       amount = StringUtils.remove(amount, ".");
/* 217 */       amount = StringUtils.remove(amount, ",");
/* 218 */       amount = StringUtils.leftPad(amount, 8, '0');
/*     */ 
/*     */       
/* 221 */       valeData.setAmount(paymentAmount);
/* 222 */       valeData.setNumber(vale);
/* 223 */       valeData.setValeTlog(account);
/* 224 */       valeData.setExpirationDate(sdf.format(date));
/*     */       
/* 226 */       if (isNewVale) {
/*     */         
/* 228 */         if (account.length() == 18) {
/* 229 */           String mascara = "";
/* 230 */           if (context.get("mascaraVale") != null) {
/* 231 */             mascara = (String)context.get("mascaraVale");
/*     */           }
/* 233 */           String storeCode = StringUtils.mid(vale, 1, 4);
/* 234 */           String terminalCode = StringUtils.mid(vale, 5, 4);
/* 235 */           String consecutivo = StringUtils.mid(vale, 9, 7);
/* 236 */           String dv1 = StringUtils.mid(vale, 16, 1);
/* 237 */           valeData.setNumControl(Util.getNumControlVale(mascara, storeCode, terminalCode, consecutivo, dv1, dv2, true));
/* 238 */           valeData.setValeTlog("8" + storeCode + terminalCode + consecutivo + dv1);
/* 239 */           valeData.setBarcode(mascara + vale + amount);
/*     */         } 
/*     */ 
/*     */         
/* 243 */         if (account.length() == 22) {
/* 244 */           String mascara = StringUtils.mid(vale, 0, 4);
/* 245 */           String storeCode = StringUtils.mid(vale, 5, 4);
/* 246 */           String terminalCode = StringUtils.mid(vale, 9, 4);
/* 247 */           String consecutivo = StringUtils.mid(vale, 13, 7);
/* 248 */           String dv1 = StringUtils.mid(vale, 20, 1);
/* 249 */           valeData.setNumControl(Util.getNumControlVale(mascara, storeCode, terminalCode, consecutivo, dv1, dv2, true));
/* 250 */           valeData.setValeTlog("8" + storeCode + terminalCode + consecutivo + dv1);
/*     */         }
/*     */       
/*     */       }
/* 254 */       else if (account.length() == 14) {
/* 255 */         String mascara = "";
/* 256 */         if (context.get("mascaraVale") != null) {
/* 257 */           mascara = (String)context.get("mascaraVale");
/*     */         }
/* 259 */         String storeCode = StringUtils.mid(vale, 0, 2);
/* 260 */         String terminalCode = StringUtils.mid(vale, 2, 3);
/* 261 */         String consecutivo = StringUtils.mid(vale, 5, 7);
/* 262 */         String dv1 = StringUtils.mid(vale, 12, 1);
/* 263 */         String numeroVale = storeCode + terminalCode + consecutivo + dv1;
/* 264 */         valeData.setValeTlog(numeroVale);
/* 265 */         valeData.setNumControl(Util.getNumControlVale(mascara, storeCode, terminalCode, consecutivo, dv1, dv2, isNewVale));
/* 266 */         valeData.setBarcode(mascara + numeroVale + dv2 + amount);
/* 267 */         valeData.setNumber(numeroVale);
/*     */       } 
/*     */ 
/*     */ 
/*     */       
/* 272 */       if (context.get("paymentAmountMonedero") != null) {
/* 273 */         ticket.setMontoMonedero((DecimalNumber)context.get("paymentAmountMonedero"));
/*     */       }
/*     */       
/* 276 */       ticket.setMontoAbonar(paymentAmount);
/* 277 */       ticket.setMonederoElectronicoEmision(vale);
/* 278 */       ticket.setValeData(valeData);
/*     */     } else {
/* 280 */       context.put("rejectedTransaction", Boolean.TRUE);
/*     */     } 
/*     */     
/* 283 */     ticket.setAbonoResponseCode(new Integer(responseCode));
/*     */     
/* 285 */     return null;
/*     */   }
/*     */ 
/*     */   
/*     */   private void evaluateVentaMonederoATG(TicketLiverpool ticket, String responseMessage, Context context) {
/* 290 */     if (ticket.getAdditionalSubType() != null && ticket
/* 291 */       .getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_MONEDERO)) {
/* 292 */       ITerminalDAO terminalDao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/* 293 */       if (Util.isWebTerminal(context, terminalDao)) {
/* 294 */         throw BcBusinessExceptionFactory.create(51038, new String[] { responseMessage });
/*     */       }
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   protected DecimalNumber getMonederoBalance(TicketLiverpool ticket, int balanceRequired) {
/* 302 */     DecimalNumber amount = null;
/* 303 */     if (ticket.getPayments() != null) {
/* 304 */       Iterator it = ticket.getPayments().iterator();
/* 305 */       while (it.hasNext()) {
/* 306 */         PaymentTransaction paymentTransaction = it.next();
/* 307 */         TerminalTenderConfigLiverpool tender = (TerminalTenderConfigLiverpool)paymentTransaction.getTender();
/*     */ 
/*     */         
/* 310 */         if (tender.getGsaId().intValue() == ConstantsLiverpoolModel.TenderConstants.VALE_MONEDERO_GSA.intValue()) {
/*     */           
/* 312 */           String monederoNeeded = ticket.getMonederoElectronicoEmision();
/* 313 */           if (monederoNeeded != null && monederoNeeded.equals(paymentTransaction.getAdditionalData().get("account"))) {
/*     */             
/* 315 */             if (balanceRequired == 1) {
/* 316 */               if (paymentTransaction.getAdditionalData("actual_balance") != null)
/* 317 */                 return (DecimalNumber)paymentTransaction.getAdditionalData("actual_balance");  continue;
/*     */             } 
/* 319 */             if (balanceRequired == 0 && 
/* 320 */               paymentTransaction.getAdditionalData("old_balance") != null) {
/* 321 */               return (DecimalNumber)paymentTransaction.getAdditionalData("old_balance");
/*     */             }
/*     */           } 
/*     */         } 
/*     */       } 
/*     */     } 
/*     */ 
/*     */     
/* 329 */     return amount;
/*     */   }
/*     */   
/*     */   private boolean validateErrorVirtualAccountNumber(TicketLiverpool ticket, String responseMessage, int responseCode, Context context) {
/* 333 */     if (ticket.getGiftsPlan() != null && ticket.getGiftsPlan().getEventoMES() != null && ticket
/* 334 */       .getGiftsPlan().getEventoMES().getVirtualAccountNumber() != null) {
/* 335 */       if (responseCode == 2) {
/* 336 */         responseMessage = (responseMessage != null && !responseMessage.trim().equals("")) ? responseMessage : Messages.get("error.CICS_DIDNT_RECEIVE_MESSAGE");
/* 337 */         ArrayList resp = new ArrayList();
/* 338 */         resp.add(new Integer(responseCode));
/* 339 */         resp.add(responseMessage);
/* 340 */         throw BcBusinessExceptionFactory.create(11013, resp.toArray());
/* 341 */       }  if (responseCode != 1) {
/* 342 */         context.put("rejectedTransaction", Boolean.TRUE);
/* 343 */         context.put("responseCode", new Integer(responseCode));
/* 344 */         context.put("responseMessage", responseMessage);
/* 345 */         return true;
/*     */       } 
/*     */     } 
/* 348 */     return false;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\ProcessAbonoMonederoResponseRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */