/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*     */ import com.synthesis.bridge.bcore.i18n.Messages;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.ProcessMessageAbstractRule;
/*     */ import com.synthesis.bridge.liverpool.bcore.daos.ISequenceDAO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.Warning;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.math.BigInteger;
/*     */ import java.text.SimpleDateFormat;
/*     */ import java.util.ArrayList;
/*     */ import java.util.Date;
/*     */ import java.util.Iterator;
/*     */ import java.util.List;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ProcessPaqueteriaResponseRule
/*     */   extends ProcessMessageAbstractRule
/*     */ {
/*     */   static Class array$B;
/*     */   
/*     */   protected String doIt(Context ctx) {
/*  32 */     (new ContextAssertions(ctx)).optional("vtolStoreResponse", (array$B == null) ? (array$B = class$("[B")) : array$B);
/*     */     
/*  34 */     if (ctx.get("vtolStoreResponse") == null) {
/*  35 */       logger.debug("ProcessPaqueteriaResponseRule-VTOL_STORE_RESPONSE null");
/*  36 */       return null;
/*     */     } 
/*     */ 
/*     */     
/*  40 */     byte[] response = (byte[])ctx.get("vtolStoreResponse");
/*     */     
/*  42 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)ctx.get("storeOptions");
/*  43 */     TicketLiverpool ticket = (TicketLiverpool)ctx.get("transaction");
/*  44 */     ctx.put("isReintentoConfirmacionOms", Boolean.FALSE);
/*  45 */     String ordenPaqueteria = null;
/*     */     
/*  47 */     int responseMessageCode = (new Integer(getStringPackedResponseValue(response, 8, 1))).intValue();
/*     */ 
/*     */     
/*  50 */     if (responseMessageCode != Integer.parseInt("84")) {
/*  51 */       logger.debug("responsePaq: " + responseMessageCode);
/*  52 */       logger.debug("Numero obtenido offline...");
/*  53 */       ordenPaqueteria = getOrdenPaqueteriaOffline(ticket.getStoreCode(), ticket.getTerminalCode(), ticket, ctx, storeOptions
/*  54 */           .getSecuencFileName());
/*     */ 
/*     */       
/*  57 */       if (responseMessageCode == 2 || responseMessageCode == 3) {
/*  58 */         List warningList = ticket.getWarningList();
/*  59 */         if (warningList == null) {
/*  60 */           warningList = new ArrayList();
/*     */         }
/*  62 */         Warning warning = new Warning();
/*  63 */         warning.setMessage(Messages.get("warning.CICS_ERROR_MESSAGE"));
/*  64 */         warning.setLarge(Boolean.FALSE);
/*  65 */         warningList.add(warning);
/*  66 */         ticket.setWarningList(warningList);
/*     */       
/*     */       }
/*     */     
/*     */     }
/*     */     else {
/*     */       
/*  73 */       int responseCode = (new Integer(getResponseCode(response))).intValue();
/*     */       
/*  75 */       if (responseCode == 1) {
/*  76 */         logger.debug("Numero obtenido de vtol...");
/*     */         
/*  78 */         this; String aux = getStringPackedResponseValue(response, 21, 5);
/*  79 */         ordenPaqueteria = StringUtils.right(aux, 10);
/*  80 */         BigInteger orden = new BigInteger("0");
/*  81 */         if (ordenPaqueteria != null && ordenPaqueteria.trim().length() > 0) {
/*  82 */           orden = new BigInteger(ordenPaqueteria);
/*     */         }
/*  84 */         if (orden.intValue() == 0) {
/*  85 */           logger.debug("numero de orden vien en cero...");
/*  86 */           logger.debug("Numero obtenido offline...");
/*     */           
/*  88 */           ordenPaqueteria = getOrdenPaqueteriaOffline(ticket.getStoreCode(), ticket.getTerminalCode(), ticket, ctx, storeOptions
/*  89 */               .getSecuencFileName());
/*     */         }
/*     */       
/*     */       } else {
/*     */         
/*  94 */         if (responseCode == 4 || responseCode == 9) {
/*  95 */           ctx.put("paqueteriaReverse", Boolean.TRUE);
/*     */           
/*  97 */           if (responseCode == 2 && 
/*  98 */             ticket.getWarningList() == null) {
/*  99 */             List warningList = new ArrayList();
/* 100 */             Warning warning = new Warning();
/* 101 */             warning.setMessage(Messages.get("error.CICS_DIDNT_RECEIVE_MESSAGE"));
/* 102 */             warning.setLarge(Boolean.FALSE);
/* 103 */             warningList.add(warning);
/* 104 */             ticket.setWarningList(warningList);
/*     */           } 
/*     */         } 
/*     */ 
/*     */         
/* 109 */         logger.debug("Obtenemos de manera local...");
/*     */ 
/*     */         
/* 112 */         ordenPaqueteria = getOrdenPaqueteriaOffline(ticket.getStoreCode(), ticket.getTerminalCode(), ticket, ctx, storeOptions
/* 113 */             .getSecuencFileName());
/*     */       } 
/*     */       
/* 116 */       String responseMessage = getResponseValue(response);
/*     */ 
/*     */       
/* 119 */       if (responseCode != 1 && responseCode != 9) {
/* 120 */         String paqueteria = "0";
/* 121 */         if (StringUtils.isNotEmpty(ordenPaqueteria)) {
/* 122 */           paqueteria = ordenPaqueteria;
/*     */         }
/* 124 */         messageErrorResponse(ticket, response, responseMessage, paqueteria, ctx);
/*     */       } 
/*     */       
/* 127 */       if ((responseCode == 4 || responseCode == 7) && 
/* 128 */         ticket.getWarningList() == null) {
/* 129 */         List warningList = ticket.getWarningList();
/*     */         
/* 131 */         if (warningList == null) {
/* 132 */           warningList = new ArrayList();
/*     */         }
/*     */         
/* 135 */         Warning warning = new Warning();
/* 136 */         warning.setMessage(Messages.get("error.CICS_DIDNT_RECEIVE_MESSAGE"));
/* 137 */         warning.setLarge(Boolean.FALSE);
/* 138 */         warningList.add(warning);
/* 139 */         ticket.setWarningList(warningList);
/*     */       } 
/*     */     } 
/*     */ 
/*     */ 
/*     */     
/* 145 */     int isResponseCode = (new Integer(getResponseCode(response))).intValue();
/* 146 */     if (isResponseCode != 1)
/*     */     {
/* 148 */       ctx.put("isReintentoConfirmacionOms", Boolean.TRUE);
/*     */     }
/*     */     
/* 151 */     if (isResponseCode == 1 && ticket.getWarningList() != null) {
/* 152 */       ticket.getWarningList().clear();
/*     */     }
/* 154 */     ticket.setPaqueteriaOrderNumber(ordenPaqueteria);
/* 155 */     if (ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.PACKAGE)) {
/* 156 */       setPaqueteriaNumberTicketSplit(ticket);
/*     */     }
/* 158 */     ctx.put("packageOrderNumber", ordenPaqueteria);
/* 159 */     return null;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   private void setPaqueteriaNumberTicketSplit(TicketLiverpool ticket) {
/* 165 */     if (ticket.getSplitTickets() != null && ticket.getSplitTickets().size() > 0) {
/* 166 */       ticket.setSplitTickets(applyValue(ticket.getSplitTickets(), ticket
/* 167 */             .getPaqueteriaOrderNumber(), ticket.isPaqueteriaOffLine()));
/*     */     }
/*     */   }
/*     */   
/*     */   private List applyValue(List splitTicket, String paqueteriaOrderNumber, boolean paqueteriaOffLine) {
/* 172 */     Iterator it = splitTicket.iterator();
/* 173 */     List newSplits = new ArrayList();
/* 174 */     boolean isApplyValue = false;
/* 175 */     while (it.hasNext()) {
/* 176 */       TicketLiverpool ticketCopia = it.next();
/* 177 */       if (!isApplyValue) {
/* 178 */         ticketCopia.setPaqueteriaOrderNumber(paqueteriaOrderNumber);
/* 179 */         ticketCopia.setPaqueteriaOffLine(paqueteriaOffLine);
/* 180 */         isApplyValue = true;
/*     */       } 
/* 182 */       newSplits.add(ticketCopia);
/*     */     } 
/* 184 */     return newSplits;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private String getOrdenPaqueteriaOffline(String storeID, String terminalID, TicketLiverpool ticket, Context ctx, String secuenceFileName) {
/*     */     String store, ordenPaqueteria;
/* 195 */     boolean isDigfor = (storeID.length() >= 4);
/* 196 */     StoreLiverpoolOptions slo = (StoreLiverpoolOptions)ctx.get("storeOptions");
/* 197 */     boolean isStorefor = slo.isStorefor();
/* 198 */     logger.debug("Inicia getOrdenPaqueteriaOffline..");
/*     */     
/* 200 */     ISequenceDAO sequenceDAO = (ISequenceDAO)DaoFactory.create(ISequenceDAO.class);
/*     */     
/* 202 */     if (ticket.getStoreKiosco() != null && ticket.getStoreKiosco().getCode() != null && !ticket.getStoreKiosco().getCode().equals("")) {
/* 203 */       logger.debug("StoreCodeOrig: " + storeID);
/* 204 */       logger.debug("storeCodeKioskoTck: " + ticket.getStoreKiosco().getCode());
/* 205 */       storeID = ticket.getStoreKiosco().getCode();
/*     */     } 
/*     */ 
/*     */     
/* 209 */     if (isDigfor) {
/* 210 */       store = StringUtils.leftPad(storeID, 3, "0");
/*     */     } else {
/* 212 */       store = StringUtils.leftPad(storeID, 2, "0");
/*     */     } 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 221 */     int sequence = 0;
/* 222 */     if (ctx.get("sequenceOrder") != null) {
/* 223 */       if (ctx.get("sequenceOrder") instanceof String) {
/* 224 */         ordenPaqueteria = (String)ctx.get("sequenceOrder");
/*     */       } else {
/* 226 */         sequence = ((Integer)ctx.get("sequenceOrder")).intValue();
/* 227 */         String paq = String.valueOf(sequence);
/*     */         
/* 229 */         paq = StringUtils.leftPad(paq, 5, "0");
/*     */ 
/*     */         
/* 232 */         ordenPaqueteria = store + "8" + paq;
/*     */       } 
/*     */     } else {
/*     */       
/* 236 */       SimpleDateFormat sdf = new SimpleDateFormat("HHmmss");
/* 237 */       String time = sdf.format(new Date());
/* 238 */       logger.debug("time: " + time);
/*     */       
/* 240 */       String total = String.valueOf(Double.parseDouble(terminalID) / Double.parseDouble(time));
/* 241 */       logger.debug("TotalSec: " + total);
/* 242 */       StringBuffer aux = new StringBuffer();
/*     */       
/* 244 */       for (int i = 0; i < total.length(); i++) {
/* 245 */         if (Character.isDigit(total.charAt(i)))
/* 246 */           aux.append(total.charAt(i)); 
/*     */       } 
/* 248 */       String nro = StringUtils.leftPad(aux.toString(), 16, "0");
/* 249 */       logger.debug("nro: " + nro);
/*     */       
/* 251 */       ordenPaqueteria = store + "9" + nro.substring(9, 14);
/* 252 */       logger.debug("Folio offline " + ordenPaqueteria);
/*     */     } 
/*     */ 
/*     */ 
/*     */     
/* 257 */     if (!ctx.getBool("isGeneratedByService")) {
/* 258 */       logger.debug("numPaqueBefore: " + ordenPaqueteria);
/* 259 */       ticket.setPaqueteriaOffLine(true);
/*     */ 
/*     */       
/* 262 */       ordenPaqueteria = StringUtils.leftPad(ordenPaqueteria, 13, "0");
/* 263 */       logger.debug("Paqueteria antes de digito 21: " + ordenPaqueteria);
/* 264 */       if (isDigfor) {
/*     */         
/* 266 */         char primerDigito = store.charAt(0);
/*     */ 
/*     */         
/* 269 */         ordenPaqueteria = ordenPaqueteria + primerDigito;
/* 270 */         logger.debug("Se obtienen los ultimos 10: + primer digito de tienda " + ordenPaqueteria);
/*     */       } else {
/* 272 */         ordenPaqueteria = Util.agregarDigito21(ordenPaqueteria);
/* 273 */         logger.debug("Se obtienen los ultimos 10: " + ordenPaqueteria);
/*     */       } 
/*     */     } 
/* 276 */     return StringUtils.right(ordenPaqueteria, 10);
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\ProcessPaqueteriaResponseRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */