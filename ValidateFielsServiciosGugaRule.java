/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcAdditionalDataRequiredException;
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*     */ import com.synthesis.bridge.bcore.daos.IItemDAO;
/*     */ import com.synthesis.bridge.bcore.entities.requests.FieldRequest;
/*     */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.Transaction;
/*     */ import com.synthesis.bridge.bcore.i18n.Messages;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.ConstantsLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.exception.BcAdditionalDataChoiceException;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.requests.FieldLiverpoolRequest;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.InfoGuga;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.util.ArrayList;
/*     */ import java.util.Iterator;
/*     */ import java.util.List;
/*     */ import java.util.Map;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ValidateFielsServiciosGugaRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*     */   protected String doIt(Context context) {
/*  37 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*     */     
/*  39 */     fillAdditionalDataForTicketGuga(context, ticket);
/*     */     
/*  41 */     if (context.get("bankCorrespondentMessageType").equals("0")) {
/*     */       
/*  43 */       validateInformationAmountsGuga(context, ticket);
/*     */       
/*  45 */       validateComission(context, ticket);
/*     */       
/*  47 */       applyProcessCC1(context, ticket);
/*     */     } 
/*     */ 
/*     */     
/*  51 */     return null;
/*     */   }
/*     */ 
/*     */   
/*     */   private void validateComission(Context context, TicketLiverpool ticket) {
/*  56 */     if (ticket.getInfoGuga() != null && ticket.getInfoGuga().getSelectedService() != null) {
/*  57 */       DecimalNumber comission = DecimalNumber.ZERO;
/*  58 */       String skuComission = ticket.getInfoGuga().getSelectedService().getSkuComission();
/*  59 */       if (skuComission != null) {
/*  60 */         IItemDAO itemDao = (IItemDAO)DaoFactory.create(IItemDAO.class);
/*  61 */         ItemLiverpool item = (ItemLiverpool)itemDao.findByCode(skuComission);
/*     */         
/*  63 */         if (item != null) {
/*  64 */           comission = item.getPrice();
/*     */         }
/*     */       } 
/*     */       
/*  68 */       ticket.getInfoGuga().setCommission(comission);
/*  69 */       context.put("commissionServicesPaymentAndExternalCards", comission);
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private void fillAdditionalDataForTicketGuga(Context context, TicketLiverpool ticket) {
/*  77 */     InfoGuga infoGuga = null;
/*     */     
/*  79 */     if (ticket.getInfoGuga() == null) {
/*  80 */       infoGuga = new InfoGuga();
/*     */     } else {
/*  82 */       infoGuga = ticket.getInfoGuga();
/*     */     } 
/*     */     
/*  85 */     if (infoGuga != null) {
/*  86 */       if (context.get("gugaResponseId") != null) {
/*  87 */         infoGuga.setIdGuga(context.get("gugaResponseId").toString());
/*     */       }
/*  89 */       if (context.get("gugaResponseLeyenda") != null && 
/*  90 */         infoGuga.getLeyendaGuga() == null) {
/*  91 */         infoGuga.setLeyendaGuga(context.get("gugaResponseLeyenda").toString());
/*     */       }
/*     */ 
/*     */       
/*  95 */       if (context.get("gugaResponseCode") != null) {
/*  96 */         infoGuga.setLastResponseCodeGuga(context.get("gugaResponseCode").toString());
/*     */       } else {
/*  98 */         infoGuga.setLastResponseCodeGuga("0");
/*     */       } 
/*     */       
/* 101 */       if (context.get("gugaResponseAuthorizationIdentification") != null) {
/* 102 */         infoGuga.setLastAuthorizationCodeGuga(context.get("gugaResponseAuthorizationIdentification").toString());
/*     */       }
/*     */ 
/*     */       
/* 106 */       if (context.get("gugaResponseCredit") != null) {
/* 107 */         Object com = context.get("gugaResponseCredit");
/* 108 */         DecimalNumber amountCredit = new DecimalNumber(com.toString());
/*     */         
/* 110 */         infoGuga.setGugaCredito(amountCredit);
/*     */       } 
/*     */       
/* 113 */       if (context.get("gugaResponseToPay") != null) {
/* 114 */         Object com = context.get("gugaResponseToPay");
/* 115 */         DecimalNumber amountToPayCredit = new DecimalNumber(com.toString());
/*     */         
/* 117 */         infoGuga.setGugaPorPagar(amountToPayCredit);
/*     */       } 
/*     */       
/* 120 */       if (context.get("gugaResponsePrePay") != null) {
/* 121 */         Object com = context.get("gugaResponsePrePay");
/* 122 */         DecimalNumber amountPrePay = new DecimalNumber(com.toString());
/*     */         
/* 124 */         infoGuga.setGugaPrePago(amountPrePay);
/*     */       } 
/*     */ 
/*     */       
/* 128 */       if (context.get("selectedOptionPaymentOfServicesAndExternalCards").toString()
/* 129 */         .equals("1") && context
/* 130 */         .get("amountsListServicesPaymentAndExternalCards") != null) {
/* 131 */         infoGuga.setGugaCredito(((List)context.get("amountsListServicesPaymentAndExternalCards"))
/* 132 */             .get(0));
/*     */       }
/*     */       
/* 135 */       ticket.setInfoGuga(infoGuga);
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   private void validateInformationAmountsGuga(Context context, TicketLiverpool ticket) {
/* 142 */     Map campoSolicita = ticket.getCamposSolicitar();
/* 143 */     String saldo = "";
/* 144 */     String referencia = "REFERENCIA: " + ticket.getInfoGuga().getReference();
/* 145 */     String servicio = ticket.getInfoGuga().getSelectedService().getNombre();
/* 146 */     saldo = "SALDO: " + Util.dataService(ticket, "SALDO");
/*     */     
/* 148 */     if (campoSolicita != null && campoSolicita.size() > 0) {
/* 149 */       OperatorSession session = (OperatorSession)context.get("session");
/* 150 */       showWarningMessage(context, servicio);
/* 151 */       Iterator it = campoSolicita.keySet().iterator();
/*     */       
/* 153 */       while (it.hasNext()) {
/* 154 */         String key = it.next();
/*     */         try {
/* 156 */           (new ContextAssertions(context)).mandatory(key, String.class);
/* 157 */           String valorCampo = (String)context.get(key);
/* 158 */           if (key.equals("MONTO")) {
/* 159 */             DecimalNumber amountContext = new DecimalNumber(valorCampo);
/* 160 */             List amountList = new ArrayList();
/* 161 */             amountList.add(amountContext);
/* 162 */             context.put("amountsListServicesPaymentAndExternalCards", amountList);
/*     */           } 
/* 164 */           campoSolicita.put(key, valorCampo);
/* 165 */         } catch (Exception e) {
/* 166 */           FieldLiverpoolRequest fieldRequest = new FieldLiverpoolRequest("fieldGuga", "alphanumeric", new Object[] { key }, key);
/*     */ 
/*     */           
/* 169 */           fieldRequest.putAdditionalInformation("labelTitle", saldo);
/* 170 */           session.addFieldRequest((FieldRequest)fieldRequest);
/* 171 */           throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*     */         } 
/*     */       } 
/* 174 */       ticket.setCamposSolicitar(campoSolicita);
/* 175 */       session.getSerializedTransaction().setTransaction((Transaction)ticket);
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   private void showWarningMessage(Context context, String servicio) {
/*     */     try {
/* 183 */       if (!context.get("selectedOptionPaymentOfServicesAndExternalCards").toString().equals("0")) {
/* 184 */         (new ContextAssertions(context)).mandatory("requestDataServicesPaymentAndExternalCards", Boolean.class);
/*     */       }
/* 186 */     } catch (Exception e) {
/* 187 */       FieldLiverpoolRequest fieldRequest = new FieldLiverpoolRequest("requestDataServicesPaymentAndExternalCards", "boolean", new Object[] { servicio }, "requestDataServicesPaymentAndExternalCards");
/* 188 */       fieldRequest.putAdditionalInformation("vtolStoreResponse", context.get("vtolStoreResponse"));
/* 189 */       throw new BcAdditionalDataChoiceException(fieldRequest, ConstantsLiverpool.ChoiceType.CHOICE_BUTTON);
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   private void createRequestForAmount(Context context) {
/* 196 */     OperatorSession session = (OperatorSession)context.get("session");
/*     */     
/* 198 */     FieldLiverpoolRequest fieldRequest = new FieldLiverpoolRequest("amountsListServicesPaymentAndExternalCards", FieldRequest.TYPE_DECIMAL(10, 2));
/* 199 */     fieldRequest.putAdditionalInformation("labelTitle", Messages.get("label.required.amountsListServicesPaymentAndExternalCards"));
/*     */     
/* 201 */     session.addFieldRequest((FieldRequest)fieldRequest);
/* 202 */     throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private void applyProcessCC1(Context context, TicketLiverpool ticket) {
/* 212 */     if (ticket.getAdditionalSubType() != null && ticket
/* 213 */       .getAdditionalSubType().is(TransactionSubtypeLiverpool.SERVICES_PAYMENT_AND_EXTERNAL_CARDS) && context
/* 214 */       .get("selectedOptionPaymentOfServicesAndExternalCards") != null && context
/* 215 */       .get("selectedOptionPaymentOfServicesAndExternalCards").toString().equals("0") && 
/* 216 */       !context.getBoolean("processedCc1", Boolean.FALSE).booleanValue())
/* 217 */       throw BcBusinessExceptionFactory.create(11550); 
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\ValidateFielsServiciosGugaRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */