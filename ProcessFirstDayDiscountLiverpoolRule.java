/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments.card;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.business.rules.transactions.ApplyDiscountToTransactionRule;
/*     */ import com.synthesis.bridge.bcore.business.util.RoundUtils;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*     */ import com.synthesis.bridge.bcore.daos.ITerminalDAO;
/*     */ import com.synthesis.bridge.bcore.entities.Discount;
/*     */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.Ticket;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*     */ import com.synthesis.bridge.bcore.i18n.Messages;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.FirstDayPromotion;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.LiverpoolDiscount;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.util.HashMap;
/*     */ import java.util.Map;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ProcessFirstDayDiscountLiverpoolRule
/*     */   extends ApplyDiscountToTransactionRule
/*     */ {
/*  33 */   private final String INVALID_AMOUNT_MSG = "message.firtsDayPayment.invalid.amount";
/*     */   
/*     */   public String doIt(Context ctx) {
/*  36 */     (new ContextAssertions(ctx))
/*  37 */       .mandatory("cardPaymentResponseDto", InputMessageLiverpoolDTO.class)
/*  38 */       .mandatory("cardPaymentResponseMap", Map.class)
/*  39 */       .mandatory("paymentAmount", DecimalNumber.class)
/*  40 */       .mandatory("transaction", TicketLiverpool.class)
/*  41 */       .mandatory("storeOptions", StoreLiverpoolOptions.class);
/*     */     
/*  43 */     Map responseMap = (Map)ctx.get("cardPaymentResponseMap");
/*  44 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)ctx.get("storeOptions");
/*     */     
/*  46 */     InputMessageLiverpoolDTO inputDTO = (InputMessageLiverpoolDTO)ctx.get("cardPaymentResponseDto");
/*  47 */     TicketLiverpool ticket = (TicketLiverpool)ctx.get("transaction");
/*     */     
/*  49 */     ITerminalDAO terminalDao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/*     */     
/*  51 */     if (Util.excludeFirstPurchaseDiscount(ctx, terminalDao, ticket) || ticket.getType().is(TransactionSubtype.RETURN) || ticket
/*  52 */       .getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_AGENCIA_VIAJES) || (ticket
/*  53 */       .getGiftsPlan() != null && ticket.getGiftsPlan().getTypePlan() != null && (ticket
/*  54 */       .getGiftsPlan().getTypePlan()
/*  55 */       .equalsIgnoreCase("2") || ticket
/*  56 */       .getGiftsPlan().getTypePlan()
/*  57 */       .equalsIgnoreCase("3"))))
/*     */     {
/*  59 */       return null;
/*     */     }
/*     */     
/*  62 */     Integer fistDayFactor = (Integer)responseMap.get("firstDayDiscountFactor");
/*  63 */     String codeDescriptor = (String)responseMap.get("openingDiscountDescriptor");
/*     */     
/*  65 */     DecimalNumber percent = DecimalNumber.ZERO;
/*  66 */     String discountDescriptor = Messages.get("liverpool.descuentos.item.primer.dia");
/*     */     
/*  68 */     if (fistDayFactor != null && fistDayFactor.intValue() > 0) {
/*  69 */       String firstDayDiscountFactors = null;
/*  70 */       if (storeOptions != null && storeOptions.isOpeningDiscountEnabled()) {
/*  71 */         firstDayDiscountFactors = storeOptions.getFirstDayDiscountFactors();
/*     */       } else {
/*  73 */         firstDayDiscountFactors = storeOptions.getOpeningDiscounts();
/*  74 */         Map descriptorMap = getDescriptor(storeOptions.getOpeningDiscountsDescriptors());
/*  75 */         if (codeDescriptor != null && descriptorMap != null && StringUtils.isNumeric(codeDescriptor) && descriptorMap.containsKey(Integer.valueOf(codeDescriptor))) {
/*  76 */           discountDescriptor = (String)descriptorMap.get(Integer.valueOf(codeDescriptor));
/*     */         }
/*     */       } 
/*     */       
/*  80 */       Map factors = processFactors(firstDayDiscountFactors);
/*  81 */       if (factors != null) {
/*  82 */         percent = (DecimalNumber)factors.get(fistDayFactor);
/*     */       }
/*     */ 
/*     */ 
/*     */       
/*  87 */       if (percent == null) {
/*  88 */         percent = DecimalNumber.ZERO;
/*     */       }
/*     */ 
/*     */       
/*  92 */       DecimalNumber originalAmount = (DecimalNumber)ctx.get("paymentAmount");
/*  93 */       if (originalAmount == null) {
/*  94 */         return Messages.get("message.firtsDayPayment.invalid.amount");
/*     */       }
/*  96 */       DecimalNumber discountAmount = percent.mul(originalAmount).div(DecimalNumber.HUNDRED);
/*  97 */       FirstDayPromotion fdp = new FirstDayPromotion();
/*  98 */       String account = inputDTO.getAccount();
/*  99 */       fdp.initialize(discountAmount, percent, account, originalAmount, fistDayFactor);
/*     */ 
/*     */       
/* 102 */       Discount discount = createDiscount(discountAmount, 1, "", originalAmount, "firstDayPayment", discountDescriptor, ctx);
/*     */       
/* 104 */       discount.setPercent(percent);
/*     */ 
/*     */       
/* 107 */       DecimalNumber procesedAmount = originalAmount.sub(discountAmount);
/* 108 */       ctx.put("paymentAmount", procesedAmount);
/* 109 */       ctx.put("firstDayDiscount", discount);
/* 110 */       ctx.put("firstDayPromotion", fdp);
/*     */     } 
/*     */     
/* 113 */     return null;
/*     */   }
/*     */   
/*     */   private Map getDescriptor(String openingDiscountsDescriptors) {
/* 117 */     Map response = null;
/* 118 */     if (openingDiscountsDescriptors != null) {
/* 119 */       response = new HashMap();
/* 120 */       String[] procesed = openingDiscountsDescriptors.split(";");
/* 121 */       for (int i = 0; i < procesed.length; i++) {
/* 122 */         String[] procesedValue = procesed[i].split("=");
/* 123 */         Integer key = Integer.valueOf(procesedValue[0]);
/* 124 */         String value = procesedValue[1];
/* 125 */         response.put(key, value);
/*     */       } 
/*     */     } 
/* 128 */     return response;
/*     */   }
/*     */   
/*     */   private Map processFactors(String firstDayDiscountFactors) {
/* 132 */     Map response = null;
/* 133 */     if (firstDayDiscountFactors != null) {
/* 134 */       response = new HashMap();
/* 135 */       String[] procesed = firstDayDiscountFactors.split(";");
/* 136 */       for (int i = 0; i < procesed.length; i++) {
/* 137 */         String[] procesedValue = procesed[i].split("=");
/* 138 */         Integer key = Integer.valueOf(procesedValue[0]);
/* 139 */         DecimalNumber value = new DecimalNumber(procesedValue[1]);
/* 140 */         response.put(key, value);
/*     */       } 
/*     */     } 
/* 143 */     return response;
/*     */   }
/*     */ 
/*     */   
/*     */   protected Discount createDiscount(DecimalNumber value, int type, String typeCode, DecimalNumber base, String reasonCode, String reasonText, Context context) {
/* 148 */     DecimalNumber amount = null;
/* 149 */     LiverpoolDiscount disc = new LiverpoolDiscount();
/*     */     
/* 151 */     if (type == 2) {
/*     */       
/* 153 */       disc.setPercent(value);
/* 154 */       amount = RoundUtils.round(value.mul(base).div(DecimalNumber.HUNDRED));
/*     */     }
/* 156 */     else if (type == 1) {
/*     */       
/* 158 */       amount = RoundUtils.round(value);
/*     */     } 
/*     */ 
/*     */     
/* 162 */     disc.setVoiding(false);
/* 163 */     disc.setBaseAmount(base);
/* 164 */     disc.setDiscount(amount);
/* 165 */     disc.setType(type);
/* 166 */     disc.setTypeCode(typeCode);
/* 167 */     disc.setReasonCode(reasonCode);
/* 168 */     disc.setReasonText(reasonText);
/* 169 */     disc.setIsFistDayPurchase(Boolean.TRUE);
/*     */     
/* 171 */     OperatorSession session = (OperatorSession)context.get("session");
/* 172 */     Ticket ticket = (Ticket)session.getSerializedTransaction().getTransaction();
/* 173 */     disc.setIndex(ticket.getDiscounts().size());
/* 174 */     return (Discount)disc;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\card\ProcessFirstDayDiscountLiverpoolRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */