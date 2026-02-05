/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.entities.configuration.StoreCashConfig;
/*     */ import com.synthesis.bridge.bcore.entities.configuration.StoreTenderConfig;
/*     */ import com.synthesis.bridge.bcore.entities.configuration.TerminalTenderConfig;
/*     */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.Ticket;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.Transaction;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.ConstantsLiverpoolModel;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.ConstantsLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.exception.BcAdditionalDataChoiceException;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.TerminalLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.TerminalTenderConfigLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.requests.FieldLiverpoolRequest;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import java.text.DecimalFormat;
/*     */ import org.apache.log4j.Logger;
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
/*     */ public class ValidateMaxAllowedAmountPaymentRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*  42 */   public static final Logger logger = Logger.getLogger(ValidateMaxAllowedAmountPaymentRule.class);
/*     */   
/*     */   protected String doIt(Context context) {
/*  45 */     (new ContextAssertions(context)).optional("paymentAmount", DecimalNumber.class);
/*     */     
/*  47 */     DecimalNumber amount = (DecimalNumber)context.get("originalPaymentAmount");
/*     */     
/*  49 */     if (context.get("paymentAmount") != null) {
/*  50 */       amount = (DecimalNumber)context.get("paymentAmount");
/*     */     }
/*     */ 
/*     */     
/*  54 */     if (context.get("foreignAmount") != null) {
/*  55 */       amount = (DecimalNumber)context.get("foreignAmount");
/*     */     }
/*     */ 
/*     */     
/*  59 */     if (context.get("originalPaymentAmount") != null) {
/*  60 */       amount = (DecimalNumber)context.get("originalPaymentAmount");
/*     */     }
/*     */     
/*  63 */     Transaction transaction = (Transaction)context.get("transaction");
/*     */ 
/*     */     
/*  66 */     if ((transaction instanceof TicketLiverpool && (((TicketLiverpool)transaction)
/*  67 */       .getType().is(TransactionSubtype.RETURN) || ((TicketLiverpool)transaction).isErrorPayment())) || ((TicketLiverpool)transaction)
/*  68 */       .getAdditionalSubType().is(TransactionSubtypeLiverpool.RETURN_LIVERPOOL_XTEND)) {
/*  69 */       return null;
/*     */     }
/*     */     
/*  72 */     if (amount == null && transaction instanceof Ticket) {
/*  73 */       amount = ((Ticket)transaction).getTotalBalance();
/*     */     }
/*     */     
/*  76 */     OperatorSession session = (OperatorSession)context.get("session");
/*     */     
/*  78 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)session.getSerializedOptions().getStoreOptions();
/*  79 */     DecimalNumber maxAmountAllowed = DecimalNumber.ZERO;
/*  80 */     if (storeOptions != null && storeOptions.getMaxAmountAllowedCashPayment() != null) {
/*  81 */       maxAmountAllowed = storeOptions.getMaxAmountAllowedCashPayment();
/*     */     }
/*     */ 
/*     */ 
/*     */     
/*  86 */     if (maxAmountAllowed != null && maxAmountAllowed.greater(DecimalNumber.ZERO) && amount != null && amount
/*  87 */       .greater(maxAmountAllowed)) {
/*     */       try {
/*  89 */         (new ContextAssertions(context)).mandatory("validMaxPayment", Boolean.class);
/*  90 */       } catch (Exception e) {
/*  91 */         FieldLiverpoolRequest fieldRequest = new FieldLiverpoolRequest("validMaxPayment", "boolean");
/*     */         
/*  93 */         fieldRequest.setArgs(new Object[] { formatDecimalNumber(amount) });
/*  94 */         throw new BcAdditionalDataChoiceException(fieldRequest, ConstantsLiverpool.ChoiceType.CHOICE_BUTTON);
/*     */       } 
/*     */       
/*  97 */       if (!context.getBool("validMaxPayment")) {
/*  98 */         throw BcBusinessExceptionFactory.create(11170);
/*     */       }
/*     */       
/* 101 */       DecimalNumber maxPaymentAmount = null;
/*     */ 
/*     */       
/* 104 */       TerminalTenderConfig terminalTenderConfig = (TerminalTenderConfig)context.get("terminalTenderConfig");
/* 105 */       if (terminalTenderConfig == null && 
/* 106 */         context.get("paymentMethod") != null) {
/* 107 */         Integer tenderId = (Integer)context.get("paymentMethod");
/*     */         
/* 109 */         TerminalLiverpoolOptions terminalOptions = (TerminalLiverpoolOptions)context.get("terminalOptions");
/* 110 */         for (int i = 0; i < terminalOptions.getAllowedTenders().size(); i++) {
/*     */           
/* 112 */           TerminalTenderConfig terminalTender = terminalOptions.getAllowedTenders().get(i);
/* 113 */           if (terminalTender.getId().compareTo(tenderId) == 0) {
/* 114 */             terminalTenderConfig = terminalTender;
/*     */           }
/*     */         } 
/*     */       } 
/*     */ 
/*     */       
/* 120 */       Integer gsaId = new Integer(0);
/* 121 */       if (terminalTenderConfig != null) {
/* 122 */         maxPaymentAmount = terminalTenderConfig.getMaxPaymentAmount();
/* 123 */         if (terminalTenderConfig instanceof TerminalTenderConfigLiverpool) {
/* 124 */           TerminalTenderConfigLiverpool terminalTenderConfigLiverpool = (TerminalTenderConfigLiverpool)terminalTenderConfig;
/* 125 */           gsaId = terminalTenderConfigLiverpool.getGsaId();
/*     */         } 
/*     */       } 
/*     */       
/* 129 */       StoreTenderConfig storeTenderConfig = (StoreTenderConfig)context.get("tenderConfig");
/* 130 */       if (storeTenderConfig != null && storeTenderConfig instanceof StoreCashConfig && ((StoreCashConfig)storeTenderConfig)
/* 131 */         .isForeignCurrency().booleanValue()) {
/* 132 */         return null;
/*     */       }
/*     */       
/* 135 */       if (maxPaymentAmount != null && maxPaymentAmount.less(amount) && gsaId
/* 136 */         .intValue() != ConstantsLiverpoolModel.TenderConstants.CASH_TENDER_GSA.intValue() && gsaId
/* 137 */         .intValue() != ConstantsLiverpoolModel.TenderConstants.VALE_MONEDERO_GSA.intValue()) {
/* 138 */         String msgError = "$ " + maxPaymentAmount.newScale(2) + " M.N";
/*     */         
/* 140 */         throw BcBusinessExceptionFactory.create(11269).arg(msgError);
/*     */       } 
/*     */     } 
/* 143 */     return null;
/*     */   }
/*     */   public static String formatDecimalNumber(DecimalNumber number) {
/* 146 */     return formatDecimalNumber(number.doubleValue());
/*     */   }
/*     */   public static String formatDecimalNumber(double number) {
/* 149 */     DecimalFormat decimalFormat = new DecimalFormat("#,##0.00 ;#,##0.00-");
/* 150 */     return decimalFormat.format(number);
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\ValidateMaxAllowedAmountPaymentRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */