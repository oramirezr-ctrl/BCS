/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.entities.PaymentTransaction;
/*     */ import com.synthesis.bridge.bcore.entities.configuration.StoreCashConfig;
/*     */ import com.synthesis.bridge.bcore.entities.configuration.StoreTenderConfig;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.Ticket;
/*     */ import com.synthesis.bridge.bcore.i18n.Messages;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.ConstantsLiverpoolModel;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.TerminalTenderConfigLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.AccountPayment;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.Warning;
/*     */ import java.util.ArrayList;
/*     */ import java.util.Iterator;
/*     */ import java.util.List;
/*     */ import org.slf4j.Logger;
/*     */ import org.slf4j.LoggerFactory;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class AntiMoneyLaunderingMaxCashRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*  34 */   static final Logger logger = LoggerFactory.getLogger(AntiMoneyLaunderingMaxCashRule.class);
/*     */   
/*     */   public String doIt(Context context) {
/*  37 */     ContextAssertions contextAssertions = new ContextAssertions(context);
/*  38 */     contextAssertions.mandatory("transaction", Ticket.class);
/*     */     
/*  40 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*  41 */     DecimalNumber totalPaymentsCash = calculateJustCashPayments((Ticket)ticket);
/*  42 */     DecimalNumber totalPayments = calculateTotalPayments((Ticket)ticket);
/*     */     
/*  44 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*  45 */     DecimalNumber maxVentaEfectivoAntiLavado = storeOptions.getMaxVentaEfectivoAntiLavado();
/*  46 */     DecimalNumber actualPayment = (DecimalNumber)context.get("paymentAmount");
/*  47 */     DecimalNumber total = totalPaymentsCash.add(actualPayment);
/*     */     
/*  49 */     StoreTenderConfig tenderConfig = (StoreTenderConfig)context.get("tenderConfig");
/*     */ 
/*     */     
/*  52 */     if (ticket != null && ticket.getAccountPayment() != null && (ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.PAYMENT_TOTAL_CARD) || ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.PAYMENT_SEGMENT_CARD))) {
/*  53 */       AccountPayment accountPayment = ticket.getAccountPayment();
/*  54 */       if (accountPayment.getCardType().equals("dilisa") || accountPayment.getCardType().equals("bancariaPropia") || accountPayment
/*  55 */         .getCardType().equals("dilisaSuburbia") || accountPayment
/*  56 */         .getCardType().equals("bancariaPropiaSuburbia") || accountPayment
/*  57 */         .getCardType().equals("VALE_SUBURBIA")) {
/*  58 */         return null;
/*     */       }
/*     */     } 
/*     */     
/*  62 */     boolean foreignMoney = false;
/*     */     
/*  64 */     if (tenderConfig != null && tenderConfig instanceof StoreCashConfig) {
/*  65 */       foreignMoney = ((StoreCashConfig)tenderConfig).isForeignCurrency().booleanValue();
/*     */     }
/*     */     
/*  68 */     if (!foreignMoney && maxVentaEfectivoAntiLavado != null && maxVentaEfectivoAntiLavado.greater(DecimalNumber.ZERO) && total
/*  69 */       .greater(maxVentaEfectivoAntiLavado)) {
/*  70 */       DecimalNumber overPayment = total.sub(maxVentaEfectivoAntiLavado);
/*  71 */       DecimalNumber validPayment = actualPayment.sub(overPayment);
/*  72 */       DecimalNumber balance = calculateBalance((Ticket)ticket, totalPayments.add(validPayment));
/*     */       
/*  74 */       if (ticket != null) {
/*  75 */         ticket.setMensajeAntilavado(true);
/*     */       }
/*     */       
/*  78 */       List warningList = (List)context.get("warningList");
/*  79 */       Warning warning = new Warning();
/*  80 */       if (warningList == null) {
/*  81 */         warningList = new ArrayList();
/*     */       }
/*     */       
/*     */       try {
/*  85 */         warning.setMessage(Messages.get("warning.antimoneylaundry.max.cash", new Object[] { balance }));
/*  86 */         warningList.add(warning);
/*  87 */         context.put("warningList", warningList);
/*  88 */       } catch (Exception e) {
/*  89 */         validPayment = DecimalNumber.ZERO;
/*  90 */         logger.error(e.getMessage());
/*     */         
/*  92 */         System.gc();
/*     */       } 
/*     */       
/*  95 */       if (validPayment.lessOrEqual(DecimalNumber.ZERO)) {
/*  96 */         throw BcBusinessExceptionFactory.create(11170);
/*     */       }
/*  98 */       context.put("paymentAmount", validPayment);
/*     */     } 
/*     */ 
/*     */     
/* 102 */     return null;
/*     */   }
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
/*     */   protected DecimalNumber calculateJustCashPayments(Ticket ticket) {
/* 115 */     DecimalNumber paymentsTotal = DecimalNumber.ZERO;
/* 116 */     List payment = ticket.getPayments();
/* 117 */     Iterator paymentIt = payment.iterator();
/*     */     
/* 119 */     while (paymentIt.hasNext()) {
/* 120 */       PaymentTransaction paymentTicket = paymentIt.next();
/* 121 */       TerminalTenderConfigLiverpool tender = (TerminalTenderConfigLiverpool)paymentTicket.getTender();
/* 122 */       if (tender.getGsaId().intValue() == ConstantsLiverpoolModel.TenderConstants.CASH_TENDER_GSA.intValue()) {
/* 123 */         paymentsTotal = paymentsTotal.add(paymentTicket.getAmount());
/*     */       }
/*     */     } 
/* 126 */     return paymentsTotal;
/*     */   }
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
/*     */   protected DecimalNumber calculateTotalPayments(Ticket ticket) {
/* 139 */     DecimalNumber paymentsTotal = DecimalNumber.ZERO;
/* 140 */     List payment = ticket.getPayments();
/* 141 */     Iterator paymentIt = payment.iterator();
/*     */     
/* 143 */     while (paymentIt.hasNext()) {
/* 144 */       PaymentTransaction paymentTicket = paymentIt.next();
/*     */       
/* 146 */       if (!paymentTicket.isVoiding()) {
/* 147 */         paymentsTotal = paymentsTotal.add(paymentTicket.getAmount()); continue;
/*     */       } 
/* 149 */       paymentsTotal = paymentsTotal.sub(paymentTicket.getAmount());
/*     */     } 
/*     */     
/* 152 */     return paymentsTotal;
/*     */   }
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
/*     */   protected DecimalNumber calculateBalance(Ticket ticket, DecimalNumber paymentsTotal) {
/* 166 */     DecimalNumber aPagar = DecimalNumber.ZERO;
/*     */     
/* 168 */     DecimalNumber transactionTotalAux = ticket.getTotal().abs();
/*     */     
/* 170 */     DecimalNumber paymentsTotalAux = paymentsTotal.abs();
/* 171 */     aPagar = transactionTotalAux.sub(paymentsTotalAux);
/* 172 */     if (aPagar.less(DecimalNumber.ZERO)) {
/* 173 */       aPagar = DecimalNumber.ZERO;
/*     */     }
/* 175 */     return aPagar;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\AntiMoneyLaunderingMaxCashRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */