/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.monedero;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcAdditionalDataRequiredException;
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.entities.requests.FieldRequest;
/*     */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.Transaction;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*     */ import com.synthesis.bridge.bcore.i18n.Messages;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.ConstantsLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.exception.BcAdditionalDataChoiceException;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.PaymentTransactionLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.requests.FieldLiverpoolRequest;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.text.DecimalFormat;
/*     */ import java.util.Iterator;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ValidateDataHipotecaVerdeRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*     */   private static final String HIPOTECA_VERDE_TARJETA_VIRTUAL = "0";
/*     */   
/*     */   protected String doIt(Context context) {
/*  34 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*     */ 
/*     */     
/*  37 */     if (paymentHipotecaVerde(context, ticket)) {
/*  38 */       throw BcBusinessExceptionFactory.create(11504);
/*     */     }
/*  40 */     if (ticket.isTrxHipotecaVerde()) {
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
/*  56 */       OperatorSession session = (OperatorSession)context.get("session");
/*     */ 
/*     */ 
/*     */       
/*  60 */       Transaction transaction = session.getSerializedTransaction().getTransaction();
/*  61 */       if (transaction instanceof TicketLiverpool) {
/*  62 */         ((TicketLiverpool)transaction).setMotivoHipotecaVerde("0");
/*     */       }
/*     */       try {
/*  65 */         (new ContextAssertions(context)).mandatory("creditNumberHipotecaVerde", String.class);
/*  66 */       } catch (Exception e) {
/*  67 */         FieldLiverpoolRequest _fieldRequest = new FieldLiverpoolRequest("creditNumberHipotecaVerde", "alphanumeric", "", "labelCreditNumberHipotecaVerdeTitle");
/*     */ 
/*     */         
/*  70 */         session.addFieldRequest((FieldRequest)_fieldRequest);
/*  71 */         throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*     */       } 
/*     */ 
/*     */       
/*  75 */       String creditNumber = (String)context.get("creditNumberHipotecaVerde");
/*  76 */       if (!StringUtils.isNumeric(creditNumber))
/*  77 */         throw BcBusinessExceptionFactory.create(11497); 
/*  78 */       if (!Util.validateCreditNumbersInfonavit(context)) {
/*  79 */         throw BcBusinessExceptionFactory.create(11496);
/*     */       }
/*     */       
/*  82 */       if (!ticket.getType().is(TransactionSubtype.SALE)) {
/*  83 */         return null;
/*     */       }
/*     */       try {
/*  86 */         (new ContextAssertions(context)).mandatory("amountAvailableAccountHV", String.class);
/*  87 */       } catch (Exception e) {
/*  88 */         FieldLiverpoolRequest _fieldRequest = new FieldLiverpoolRequest("amountAvailableAccountHV", "alphanumeric", "", "labelAmountAvailableAccountHVTitle");
/*     */ 
/*     */         
/*  91 */         session.addFieldRequest((FieldRequest)_fieldRequest);
/*  92 */         throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*     */       } 
/*     */       
/*  95 */       String amountAccountHV = (String)context.get("amountAvailableAccountHV");
/*  96 */       if (!StringUtils.isNumeric(creditNumber)) {
/*  97 */         throw BcBusinessExceptionFactory.create(11497);
/*     */       }
/*     */       try {
/* 100 */         (new ContextAssertions(context)).mandatory("isValidInformationCreditHV", Boolean.class);
/* 101 */       } catch (Exception e) {
/*     */         
/* 103 */         DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");
/*     */ 
/*     */ 
/*     */ 
/*     */         
/* 108 */         FieldLiverpoolRequest fieldRequest = new FieldLiverpoolRequest("isValidInformationCreditHV", "boolean", new Object[] { creditNumber, decimalFormat.format(new Double(amountAccountHV)) }, "isValidInformationCreditHV");
/*     */         
/* 110 */         fieldRequest.putAdditionalInformation("labelTitle", 
/* 111 */             Messages.get("label.required.labelValidInformationCreditHVTitle", new Object[] {
/* 112 */                 creditNumber, decimalFormat.format(new Double(amountAccountHV)) }));
/* 113 */         throw new BcAdditionalDataChoiceException(fieldRequest, ConstantsLiverpool.ChoiceType.CHOICE_BUTTON);
/*     */       } 
/*     */     } 
/*     */ 
/*     */     
/* 118 */     return null;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   protected boolean paymentHipotecaVerde(Context context, TicketLiverpool ticketLiverpool) {
/* 128 */     Integer paymentMethod = (Integer)context.get("paymentMethod");
/* 129 */     boolean paymentHV = false;
/* 130 */     if (paymentMethod != null && paymentMethod.equals(ConstantsLiverpool.PaymentMethod.HIPOTECA_VERDE)) {
/*     */       
/* 132 */       Iterator it = ticketLiverpool.getPayments().iterator();
/* 133 */       while (it.hasNext()) {
/* 134 */         PaymentTransactionLiverpool paymentTransactionLiverpool = it.next();
/* 135 */         if (paymentTransactionLiverpool.getTender().getId().equals(ConstantsLiverpool.PaymentMethod.HIPOTECA_VERDE)) {
/* 136 */           paymentHV = true;
/*     */           break;
/*     */         } 
/*     */       } 
/*     */     } 
/* 141 */     return paymentHV;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\monedero\ValidateDataHipotecaVerdeRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */