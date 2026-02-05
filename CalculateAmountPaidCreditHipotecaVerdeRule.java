/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.monedero;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*     */ import com.synthesis.bridge.bcore.i18n.Messages;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.HipotecaVerdeConfig;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemTicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.Warning;
/*     */ import java.util.ArrayList;
/*     */ import java.util.List;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class CalculateAmountPaidCreditHipotecaVerdeRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*     */   protected String doIt(Context context) {
/*  26 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*     */ 
/*     */     
/*  29 */     if (!ticket.getType().is(TransactionSubtype.SALE)) {
/*  30 */       return null;
/*     */     }
/*     */     
/*  33 */     if (context.get("validMaxPayment") != null)
/*  34 */       return null; 
/*  35 */     Boolean isValidInformationCredit = context.getBoolean("isValidInformationCreditHV", Boolean.FALSE);
/*  36 */     if (ticket.isTrxHipotecaVerde() && Boolean.TRUE.equals(isValidInformationCredit)) {
/*  37 */       calculateAmountPaid(context);
/*  38 */       generateWarningForPayment(context);
/*     */     } 
/*     */     
/*  41 */     return null;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   protected void calculateAmountPaid(Context context) {
/*  49 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*  50 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*  51 */     HipotecaVerdeConfig hipotecaVerdeConfig = storeOptions.getHipotecaVerdeConfig();
/*  52 */     ItemTicketLiverpool itemTicketLiverpool = ticket.getItems().get(0);
/*  53 */     ItemLiverpool itemLiverpool = (ItemLiverpool)itemTicketLiverpool.getItem();
/*     */ 
/*     */     
/*  56 */     DecimalNumber iva = DecimalNumber.ONE.add(itemLiverpool.getIvaType().getPercentage().div(DecimalNumber.HUNDRED));
/*  57 */     DecimalNumber total = ticket.getTotal().sub(ticket.getDiscountsTransactionTotal());
/*     */ 
/*     */ 
/*     */     
/*  61 */     DecimalNumber totalBoletaSinIVA = total.div(iva);
/*     */ 
/*     */     
/*  64 */     DecimalNumber percentageCommission = DecimalNumber.ONE;
/*  65 */     if (hipotecaVerdeConfig.getPercentageCommission() != null) {
/*  66 */       percentageCommission = (new DecimalNumber(hipotecaVerdeConfig.getPercentageCommission() + ".00")).div(DecimalNumber.HUNDRED);
/*     */     }
/*     */ 
/*     */     
/*  70 */     DecimalNumber comisionSinIVA = totalBoletaSinIVA.mul(percentageCommission);
/*     */ 
/*     */     
/*  73 */     DecimalNumber comisionConIVA = comisionSinIVA.mul(iva);
/*     */ 
/*     */     
/*  76 */     DecimalNumber IVANoDeducible = comisionConIVA.sub(comisionSinIVA);
/*     */ 
/*     */     
/*  79 */     DecimalNumber creditAvailable = new DecimalNumber((String)context.get("amountAvailableAccountHV"));
/*     */ 
/*     */     
/*  82 */     DecimalNumber pagoCliente = total.sub(creditAvailable).sub(IVANoDeducible);
/*     */     
/*  84 */     if (pagoCliente.lessOrEqual(DecimalNumber.ZERO)) {
/*  85 */       pagoCliente = DecimalNumber.ZERO;
/*     */     }
/*     */ 
/*     */     
/*  89 */     DecimalNumber paymentHP = total.sub(pagoCliente);
/*     */ 
/*     */     
/*  92 */     context.put("paymentAmount", paymentHP.newScale(2));
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   protected void generateWarningForPayment(Context context) {
/* 102 */     List warningList = (List)context.get("warningList");
/* 103 */     Warning warning = new Warning();
/* 104 */     if (warningList == null) {
/* 105 */       warningList = new ArrayList();
/*     */     }
/* 107 */     DecimalNumber paymentAmount = (DecimalNumber)context.get("paymentAmount");
/* 108 */     warning.setMessage(Messages.get("warning.payment.amount.credit.infonavit", new Object[] { paymentAmount
/* 109 */             .newScale(2) }));
/* 110 */     warningList.add(warning);
/* 111 */     context.put("warningList", warningList);
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\monedero\CalculateAmountPaidCreditHipotecaVerdeRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */