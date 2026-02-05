/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments.card;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.entities.MerchandiseHierarchyGroup;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemTicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.SeccionQps;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import java.util.ArrayList;
/*     */ import java.util.Iterator;
/*     */ import java.util.List;
/*     */ import org.slf4j.Logger;
/*     */ import org.slf4j.LoggerFactory;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class EvaluateQPSpaymentRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*  27 */   private static final Logger logger = LoggerFactory.getLogger(EvaluateQPSpaymentRule.class.getName());
/*     */ 
/*     */   
/*     */   protected String doIt(Context context) {
/*  31 */     (new ContextAssertions(context)).mandatory("transaction", TicketLiverpool.class)
/*  32 */       .optional("cardPaymentResponseDto", InputMessageLiverpoolDTO.class)
/*  33 */       .mandatory("storeOptions", StoreLiverpoolOptions.class);
/*     */ 
/*     */     
/*  36 */     InputMessageLiverpoolDTO inputDTO = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/*     */     
/*  38 */     if (inputDTO != null) {
/*  39 */       TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*  40 */       StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*     */       
/*  42 */       DecimalNumber montoQps = DecimalNumber.ZERO;
/*  43 */       if (storeOptions.getQpsDepts() != null) {
/*  44 */         montoQps = validaSeccionesQps(ticket, storeOptions);
/*     */       }
/*     */       
/*     */       try {
/*  48 */         if (montoQps != null)
/*     */         {
/*  50 */           DecimalNumber paymentAmount = (DecimalNumber)context.get("paymentAmount");
/*  51 */           if (paymentAmount != null && paymentAmount.lessOrEqual(montoQps) && ticket.getType().is(TransactionSubtypeLiverpool.SALE)) {
/*  52 */             inputDTO.setQps(true);
/*     */           }
/*     */         }
/*     */       
/*  56 */       } catch (Exception e) {
/*  57 */         logger.error("Error validando QPS" + e, e);
/*     */       } 
/*     */     } 
/*  60 */     return null;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private DecimalNumber validaSeccionesQps(TicketLiverpool ticket, StoreLiverpoolOptions storeOptions) {
/*  70 */     List listQps = populateQPSlist(storeOptions.getQpsDepts());
/*  71 */     if (listQps != null && listQps.size() > 0) {
/*  72 */       Iterator iItem = ticket.getItems().iterator();
/*  73 */       while (iItem.hasNext()) {
/*  74 */         ItemTicketLiverpool itemTicket = iItem.next();
/*  75 */         Iterator iListQps = listQps.iterator();
/*  76 */         while (iListQps.hasNext()) {
/*  77 */           SeccionQps seccionQps = iListQps.next();
/*  78 */           MerchandiseHierarchyGroup group = ((ItemLiverpool)itemTicket.getItem()).getHierarchyGroup();
/*  79 */           if (group != null && group.getCode() != null && seccionQps
/*  80 */             .getId().equalsIgnoreCase(group.getCode())) {
/*  81 */             return new DecimalNumber(seccionQps.getMonto());
/*     */           }
/*     */         } 
/*     */       } 
/*     */     } 
/*  86 */     return null;
/*     */   }
/*     */   
/*     */   private List populateQPSlist(String qpsString) {
/*  90 */     ArrayList qpsList = new ArrayList();
/*  91 */     if (qpsString != null) {
/*  92 */       String[] qpsDepts = qpsString.split(",");
/*     */ 
/*     */       
/*  95 */       for (int i = 0; i < qpsDepts.length; i++) {
/*  96 */         SeccionQps tempQpsSection = new SeccionQps();
/*  97 */         String[] qpsDept = qpsDepts[i].split("=");
/*  98 */         tempQpsSection.setId(qpsDept[0]);
/*  99 */         tempQpsSection.setMonto(qpsDept[1]);
/* 100 */         qpsList.add(tempQpsSection);
/*     */       } 
/*     */     } 
/* 103 */     return qpsList;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\card\EvaluateQPSpaymentRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */