/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*     */ import ar.com.retailsolutions.promo.client.IResponseLine;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*     */ import com.synthesis.bridge.bcore.daos.ITerminalDAO;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.Ticket;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.ConstantsLiverpoolModel;
/*     */ import com.synthesis.bridge.liverpool.bcore.daos.ICardPaymentPlanDAO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.InstallmentsDTO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemTicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.LiverpoolCardPrefix;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.LiverpoolPaymentPlan;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.PaymentPlanToShowDTO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.TenderPlan;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.TerminalTenderConfigLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.promo.PaymentPlanBenefitDataLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.promo.PaymentPlanProcessedLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.util.ArrayList;
/*     */ import java.util.Iterator;
/*     */ import java.util.List;
/*     */ import java.util.Map;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ import org.apache.log4j.Logger;
/*     */ 
/*     */ public class CreateAndFilterCardPaymentPlanListRule extends BusinessAbstractRule {
/*  31 */   private static final Logger logger = Logger.getLogger(CreateAndFilterCardPaymentPlanListRule.class);
/*     */ 
/*     */   
/*     */   protected String doIt(Context context) {
/*  35 */     (new ContextAssertions(context)).mandatory("transaction", TicketLiverpool.class)
/*  36 */       .mandatory("terminalTenderConfig", TerminalTenderConfigLiverpool.class)
/*  37 */       .mandatory("storeOptions", StoreLiverpoolOptions.class)
/*  38 */       .optional("realAmount", DecimalNumber.class)
/*  39 */       .optional("cardPrefix", LiverpoolCardPrefix.class)
/*  40 */       .optional("cardPaymentResponseDto", InputMessageLiverpoolDTO.class);
/*  41 */     LiverpoolCardPrefix cardPrefix = (LiverpoolCardPrefix)context.get("cardPrefix");
/*     */ 
/*     */     
/*  44 */     InputMessageLiverpoolDTO inputDTO = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/*     */     
/*  46 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*  47 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*  48 */     DecimalNumber paymentAmount = (DecimalNumber)context.get("originalPaymentAmount");
/*  49 */     if (paymentAmount == null) {
/*  50 */       paymentAmount = ticket.getTotalBalance();
/*     */     }
/*  52 */     if (Boolean.TRUE.equals(ticket.getProperties().get("isTentativeBalance"))) {
/*  53 */       paymentAmount = ticket.getTotal();
/*     */     }
/*     */     
/*  56 */     List promoPaymentPlans = ticket.getPromoPaymentPlans();
/*     */ 
/*     */     
/*  59 */     TerminalTenderConfigLiverpool terminalTenderConfig = (TerminalTenderConfigLiverpool)context.get("terminalTenderConfig");
/*  60 */     String gsaTenderId = terminalTenderConfig.getGsaId().toString();
/*     */     
/*  62 */     String prefix = "0";
/*     */     
/*  64 */     if (inputDTO.getLogo() != null) {
/*  65 */       prefix = inputDTO.getLogo();
/*  66 */     } else if (cardPrefix != null && cardPrefix.getPrefix() != null) {
/*  67 */       prefix = cardPrefix.getPrefix();
/*     */     } 
/*     */ 
/*     */ 
/*     */     
/*  72 */     if (prefix.equals("0") || (prefix.length() == 2 && inputDTO.getLogo() == null)) {
/*  73 */       prefix = inputDTO.getAccount();
/*     */     }
/*     */     
/*  76 */     List responsePaymentPlan = findPaymentPlans(new Short(gsaTenderId), prefix, ticket, paymentAmount, context);
/*     */     
/*  78 */     responsePaymentPlan.addAll(findPaymentPlanBenefits(promoPaymentPlans, new Short(gsaTenderId), prefix, ticket, storeOptions, paymentAmount));
/*     */     
/*  80 */     responsePaymentPlan = orderPaymentPlanList(responsePaymentPlan, storeOptions);
/*     */     
/*  82 */     context.put("responsePaymentPlan", responsePaymentPlan);
/*     */     
/*  84 */     return null;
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
/*     */   private List findPaymentPlans(Short tenderId, String prefix, TicketLiverpool ticket, DecimalNumber paymentAmount, Context context) {
/*  98 */     List paymentPlans = new ArrayList();
/*     */     
/* 100 */     ICardPaymentPlanDAO cardPaymentPlanDAO = (ICardPaymentPlanDAO)DaoFactory.create(ICardPaymentPlanDAO.class);
/*     */     
/* 102 */     List cardPaymentPlans = cardPaymentPlanDAO.getCardPaymentPlanDAO();
/*     */     
/* 104 */     if (cardPaymentPlans != null) {
/*     */       
/* 106 */       Iterator i = cardPaymentPlans.iterator();
/*     */       
/* 108 */       int countIndex = -1;
/*     */       
/* 110 */       while (i.hasNext()) {
/*     */         
/* 112 */         countIndex++;
/*     */         
/* 114 */         TenderPlan tenderPlan = i.next();
/*     */ 
/*     */ 
/*     */         
/* 118 */         if (tenderPlan.isEnabled()) {
/* 119 */           String[] tenderIdList = null;
/* 120 */           if (StringUtils.isNotEmpty(tenderPlan.getTenderId())) {
/* 121 */             tenderIdList = tenderPlan.getTenderId().split(",");
/*     */           }
/*     */           
/* 124 */           if (Util.isValueInArray(tenderId.intValue() + "", tenderIdList) && 
/* 125 */             Util.isValid(tenderPlan.getIncludedTransactions().replaceAll("\n", "").trim(), ticket
/* 126 */               .getAdditionalSubType().getCode())) {
/* 127 */             if ((tenderPlan.isEnabledCustomer() && tenderPlan.isEnabledEmployee()) || (tenderPlan
/* 128 */               .isEnabledEmployee() && ticket.isEmployeeTransaction()) || (tenderPlan
/* 129 */               .isEnabledCustomer() && !ticket.isEmployeeTransaction())) {
/*     */               
/* 131 */               String[] excludedList = null;
/*     */               
/* 133 */               String excludedPrefix = tenderPlan.getExcludedPrefixes();
/* 134 */               if (StringUtils.isNotEmpty(excludedPrefix)) {
/* 135 */                 excludedList = excludedPrefix.split(",");
/*     */               }
/*     */               
/* 138 */               if (!Util.isPrefixInArray(prefix, excludedList)) {
/*     */                 
/* 140 */                 String[] includedList = null;
/*     */                 
/* 142 */                 String includedPrefix = tenderPlan.getIncludedPrefixes();
/*     */                 
/* 144 */                 if (includedPrefix != null && includedPrefix.trim().length() > 0) {
/* 145 */                   includedList = includedPrefix.split(",");
/*     */                 }
/*     */                 
/* 148 */                 if (includedList == null || Util.isPrefixInArray(prefix, includedList)) {
/* 149 */                   LiverpoolPaymentPlan liverpoolPaymentPlan = new LiverpoolPaymentPlan();
/* 150 */                   liverpoolPaymentPlan.setPlanId(tenderPlan.getPlanId());
/* 151 */                   liverpoolPaymentPlan.setDescriptionDisplay(tenderPlan.getDisplayDescription());
/* 152 */                   liverpoolPaymentPlan.setDescriptionPrint(tenderPlan.getPrintDescription());
/* 153 */                   liverpoolPaymentPlan.setAccountPromo(tenderPlan.getTipoPlan());
/* 154 */                   liverpoolPaymentPlan.setIsInterest(new Boolean(tenderPlan.isInterest()));
/* 155 */                   liverpoolPaymentPlan.setIsPromoPlan(Boolean.FALSE);
/* 156 */                   liverpoolPaymentPlan.setAccountTenderPlan(tenderPlan.getAccount());
/*     */ 
/*     */ 
/*     */                   
/* 160 */                   liverpoolPaymentPlan.setTotalAmount(paymentAmount);
/*     */ 
/*     */ 
/*     */                   
/* 164 */                   liverpoolPaymentPlan.setPaymentPlanIndex(countIndex);
/*     */                   
/* 166 */                   String installments = tenderPlan.getInstallments();
/*     */                   
/* 168 */                   String[] installmentsList = null;
/* 169 */                   if (StringUtils.isNotEmpty(installments)) {
/* 170 */                     installmentsList = installments.split(",");
/*     */                   }
/*     */                   
/* 173 */                   if (installmentsList != null) {
/* 174 */                     for (int j = 0; j < installmentsList.length; j++) {
/* 175 */                       InstallmentsDTO installmentDto = new InstallmentsDTO();
/* 176 */                       installmentDto.setInstallments(Integer.valueOf(installmentsList[j]));
/* 177 */                       liverpoolPaymentPlan.getInstallments().add(installmentDto);
/*     */                     } 
/*     */                   }
/* 180 */                   paymentPlans.add(liverpoolPaymentPlan);
/*     */                 } 
/*     */               } 
/*     */             } 
/*     */           }
/*     */         } 
/*     */       } 
/*     */     } 
/*     */ 
/*     */ 
/*     */     
/* 191 */     ITerminalDAO terminalDao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/* 192 */     boolean isTerminalSuburbia = Util.isSuburbiaTerminal(context, terminalDao);
/* 193 */     if (isTerminalSuburbia && paymentPlans.size() > 0) {
/* 194 */       String valeSuburbia = (String)context.get("cardPaymentCardType");
/* 195 */       if (valeSuburbia != null && valeSuburbia.equals("VALE_SUBURBIA") && (
/* 196 */         (LiverpoolPaymentPlan)paymentPlans.get(0)).getPlanId() != null) {
/* 197 */         int planId = ((LiverpoolPaymentPlan)paymentPlans.get(0)).getPlanId().intValue();
/* 198 */         if (planId == 200) {
/* 199 */           paymentPlans.remove(0);
/*     */         }
/*     */       } 
/*     */     } 
/*     */ 
/*     */     
/* 205 */     return paymentPlans;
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
/*     */ 
/*     */   
/*     */   private List findPaymentPlanBenefits(List promoPaymentPlans, Short tenderId, String prefix, TicketLiverpool ticket, StoreLiverpoolOptions storeOptions, DecimalNumber paymentAmount) {
/* 221 */     Short tenderId2 = tenderId;
/* 222 */     if (tenderId2.intValue() == ConstantsLiverpoolModel.TenderConstants.LPC_TENDER_GSA.intValue()) {
/* 223 */       tenderId2 = new Short(ConstantsLiverpoolModel.TenderConstants.DILISA_TENDER_GSA.toString());
/*     */     }
/* 225 */     List paymentPlans = new ArrayList();
/*     */     
/* 227 */     if (promoPaymentPlans != null) {
/*     */       
/* 229 */       Iterator i = promoPaymentPlans.iterator();
/* 230 */       while (i.hasNext()) {
/* 231 */         PaymentPlanProcessedLiverpool paymentPlanProcessedLiverpool = i.next();
/*     */         
/* 233 */         if (paymentPlanProcessedLiverpool.getPaymentPlanBenefits() != null && paymentPlanProcessedLiverpool
/* 234 */           .getPaymentPlanBenefits().size() > 0) {
/* 235 */           Iterator iBenefit = paymentPlanProcessedLiverpool.getPaymentPlanBenefits().iterator();
/*     */           
/* 237 */           while (iBenefit.hasNext()) {
/*     */             
/* 239 */             PaymentPlanBenefitDataLiverpool promoBenefitLiverpool = iBenefit.next();
/*     */             
/*     */             try {
/* 242 */               String tender = promoBenefitLiverpool.getTender();
/* 243 */               String[] tendersString = tender.split(",");
/* 244 */               Short[] tenders = new Short[tendersString.length];
/* 245 */               for (int k = 0; k < tendersString.length; k++) {
/* 246 */                 tenders[k] = new Short(tendersString[k]);
/*     */               }
/*     */               
/* 249 */               if (ArrayUtils.contains((Object[])tenders, tenderId2))
/*     */               {
/* 251 */                 String[] includedList = null;
/* 252 */                 String[] excludedList = null;
/*     */                 
/* 254 */                 String prefixPromo = promoBenefitLiverpool.getPrefixes();
/*     */                 
/* 256 */                 if (StringUtils.isNotEmpty(prefixPromo)) {
/* 257 */                   includedList = prefixPromo.split(",");
/*     */                 }
/*     */                 
/* 260 */                 String excludedPrefix = promoBenefitLiverpool.getExcludedPrefixes();
/*     */                 
/* 262 */                 if (StringUtils.isNotEmpty(excludedPrefix)) {
/* 263 */                   excludedList = excludedPrefix.split(",");
/*     */                 }
/*     */                 
/* 266 */                 if (!Util.isPrefixInArray(prefix, excludedList))
/*     */                 {
/* 268 */                   if (includedList == null || Util.isPrefixInArray(prefix, includedList))
/*     */                   {
/* 270 */                     String planIdPromo = promoBenefitLiverpool.getPlanId().toString();
/* 271 */                     Integer planId = Integer.valueOf(planIdPromo);
/*     */                     
/* 273 */                     String planName = promoBenefitLiverpool.getPlanName();
/*     */                     
/* 275 */                     LiverpoolPaymentPlan liverpoolPaymentPlan = new LiverpoolPaymentPlan();
/* 276 */                     liverpoolPaymentPlan.setPlanId(planId);
/* 277 */                     liverpoolPaymentPlan.setDescriptionDisplay(planName);
/*     */                     
/* 279 */                     liverpoolPaymentPlan.setIsPromoPlan(Boolean.TRUE);
/* 280 */                     liverpoolPaymentPlan.setDescriptionPrint(promoBenefitLiverpool.getPrinterMsg());
/* 281 */                     liverpoolPaymentPlan.setDescriptionTlog(promoBenefitLiverpool.getTlogMsg());
/* 282 */                     liverpoolPaymentPlan.setAccountPromo(promoBenefitLiverpool.getAccount());
/* 283 */                     String installments = promoBenefitLiverpool.getInstallments();
/* 284 */                     String[] installmentsList = new String[0];
/* 285 */                     if (installments != null && !installments.equals("")) {
/* 286 */                       installmentsList = installments.split(",");
/*     */                     }
/*     */ 
/*     */ 
/*     */                     
/* 291 */                     Map appliedMap = new HashMap();
/* 292 */                     liverpoolPaymentPlan.setTotalAmount(
/* 293 */                         calculateTotalPaymentBenefitAmount((Ticket)ticket, appliedMap, paymentAmount, promoBenefitLiverpool));
/* 294 */                     String minLimit = null;
/*     */                     try {
/* 296 */                       minLimit = promoBenefitLiverpool.getMinLimit();
/* 297 */                     } catch (Exception exception) {}
/*     */ 
/*     */ 
/*     */                     
/* 301 */                     String account = null;
/*     */                     try {
/* 303 */                       account = promoBenefitLiverpool.getAccount();
/* 304 */                     } catch (Exception exception) {}
/*     */ 
/*     */ 
/*     */                     
/* 308 */                     String displayMessage = null;
/*     */                     try {
/* 310 */                       displayMessage = promoBenefitLiverpool.getDisplayMessage();
/* 311 */                     } catch (Exception exception) {}
/*     */ 
/*     */ 
/*     */                     
/* 315 */                     String paymentPlanPresDif = "";
/*     */                     
/* 317 */                     if (storeOptions.getPaymentPlanPresDif() != null) {
/* 318 */                       paymentPlanPresDif = storeOptions.getPaymentPlanPresDif();
/*     */                     }
/*     */                     
/* 321 */                     PaymentPlanToShowDTO paymentPlanToShow = new PaymentPlanToShowDTO(tender, planName, installments, minLimit, prefixPromo, excludedPrefix, planIdPromo, null, appliedMap, account, displayMessage, paymentPlanPresDif);
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */                     
/* 328 */                     LiverpoolPaymentPlan paymentPlanDTOInTheList = isPaymentPlanInTheList(paymentPlans, paymentPlanToShow);
/*     */                     
/* 330 */                     if (paymentPlanDTOInTheList == null) {
/*     */                       
/* 332 */                       liverpoolPaymentPlan.setConditionParticipant(promoBenefitLiverpool
/* 333 */                           .getConditionParticipant());
/*     */ 
/*     */ 
/*     */                       
/* 337 */                       liverpoolPaymentPlan.setPaymentPlanToShowDTO(paymentPlanToShow);
/*     */                       
/* 339 */                       liverpoolPaymentPlan.setBenefitInstallment(installmentsList);
/* 340 */                       if (installmentsList.length > 0) {
/* 341 */                         for (int j = 0; j < installmentsList.length; j++) {
/* 342 */                           InstallmentsDTO installmentDto = new InstallmentsDTO();
/* 343 */                           installmentDto
/* 344 */                             .setInstallments(Integer.valueOf(installmentsList[j]));
/* 345 */                           liverpoolPaymentPlan.getInstallments().add(installmentDto);
/*     */                         } 
/*     */                       }
/* 348 */                       paymentPlans.add(liverpoolPaymentPlan);
/*     */                       continue;
/*     */                     } 
/* 351 */                     if (promoBenefitLiverpool.getConditionParticipant() != null) {
/* 352 */                       paymentPlanDTOInTheList.getConditionParticipant()
/* 353 */                         .addAll(promoBenefitLiverpool.getConditionParticipant());
/*     */                     }
/*     */ 
/*     */ 
/*     */ 
/*     */                     
/* 359 */                     processPlanSequence((Ticket)ticket, paymentPlanDTOInTheList, paymentPlanToShow, paymentAmount);
/*     */                   }
/*     */                 
/*     */                 }
/*     */               }
/*     */             
/* 365 */             } catch (Exception e) {
/* 366 */               logger.error("Error: " + e, e);
/*     */             } 
/*     */           } 
/*     */         } 
/*     */       } 
/*     */     } 
/*     */ 
/*     */     
/* 374 */     return paymentPlans;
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
/*     */   private void processPlanSequence(Ticket ticket, LiverpoolPaymentPlan paymentPlanDTOInTheList, PaymentPlanToShowDTO paymentPlanToShow, DecimalNumber paymentAmount) {
/* 388 */     DecimalNumber totalAmountToAdd = new DecimalNumber("0");
/* 389 */     Map paymentPlanInTheListAppliedMap = paymentPlanDTOInTheList.getPaymentPlanToShowDTO().getAppliedMap();
/* 390 */     Map newAppliedLines = paymentPlanToShow.getAppliedMap();
/* 391 */     Iterator newLinesIterator = newAppliedLines.entrySet().iterator();
/* 392 */     while (newLinesIterator.hasNext()) {
/* 393 */       Map.Entry line = newLinesIterator.next();
/* 394 */       Integer key = (Integer)line.getKey();
/* 395 */       DecimalNumber amount = (DecimalNumber)line.getValue();
/*     */ 
/*     */       
/* 398 */       if (!paymentPlanInTheListAppliedMap.containsKey(key)) {
/*     */ 
/*     */         
/* 401 */         ItemTicketLiverpool itemTicket = (ItemTicketLiverpool)ticket.getItemTicket(key.intValue());
/*     */         
/* 403 */         if (amount.doubleValue() < 0.0D) {
/* 404 */           amount = new DecimalNumber("0");
/*     */         }
/* 406 */         paymentPlanInTheListAppliedMap.put(key, amount);
/* 407 */         totalAmountToAdd = totalAmountToAdd.add(amount);
/*     */       } 
/*     */     } 
/*     */ 
/*     */     
/* 412 */     if (totalAmountToAdd.doubleValue() > 0.0D) {
/* 413 */       DecimalNumber total = paymentPlanDTOInTheList.getTotalAmount().add(totalAmountToAdd);
/* 414 */       if (paymentAmount == null) {
/* 415 */         paymentAmount = ticket.getTotalBalance();
/*     */       }
/*     */       
/* 418 */       if (total.doubleValue() > paymentAmount.doubleValue()) {
/* 419 */         total = paymentAmount;
/*     */       }
/* 421 */       paymentPlanDTOInTheList.setTotalAmount(total);
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private LiverpoolPaymentPlan isPaymentPlanInTheList(List lista, PaymentPlanToShowDTO newPaymentPlan) {
/* 433 */     Iterator it = lista.iterator();
/* 434 */     while (it.hasNext()) {
/* 435 */       LiverpoolPaymentPlan paymentPlanDTO = it.next();
/* 436 */       PaymentPlanToShowDTO paymentPlan = paymentPlanDTO.getPaymentPlanToShowDTO();
/* 437 */       if (paymentPlan.getTender().equals(newPaymentPlan.getTender()) && paymentPlan
/* 438 */         .getPlanName().equals(newPaymentPlan.getPlanName()) && paymentPlan
/* 439 */         .getInstallments().equals(newPaymentPlan.getInstallments()) && paymentPlan
/* 440 */         .getMinLimit().equals(newPaymentPlan.getMinLimit()) && paymentPlan
/* 441 */         .getPrefix().equals(newPaymentPlan.getPrefix()) && paymentPlan
/* 442 */         .getExcludedPrefix().equals(newPaymentPlan.getExcludedPrefix()) && paymentPlan
/* 443 */         .getPlanId().equals(newPaymentPlan.getPlanId())) {
/* 444 */         return paymentPlanDTO;
/*     */       }
/*     */     } 
/* 447 */     return null;
/*     */   }
/*     */ 
/*     */   
/*     */   private DecimalNumber calculateTotalPaymentBenefitAmount(Ticket ticket, Map appliedMap, DecimalNumber paymentAmount, PaymentPlanBenefitDataLiverpool paymentPlanBenefitDataLiverpool) {
/* 452 */     DecimalNumber total = new DecimalNumber(0);
/*     */ 
/*     */ 
/*     */     
/* 456 */     Iterator itApply = paymentPlanBenefitDataLiverpool.getAppliedLines().iterator();
/* 457 */     while (itApply.hasNext()) {
/*     */       
/* 459 */       IResponseLine apply = itApply.next();
/* 460 */       Iterator itItems = ticket.getItems().iterator();
/* 461 */       boolean encontre = false;
/*     */       
/* 463 */       while (itItems.hasNext() && !encontre) {
/*     */         
/* 465 */         ItemTicketLiverpool item = itItems.next();
/* 466 */         if (apply.getSequence() == item.getPromoSequence() && !item.isHasAmountDefault()) {
/*     */           
/* 468 */           DecimalNumber totalItemAmount = item.getExtendedPrice().abs().sub(item.getDiscountPromoTotal().abs()).sub(item.getTotalProratedTotalDiscount().abs());
/*     */           
/* 470 */           if (item.getTotalProratedPaymentPlan() != null) {
/* 471 */             totalItemAmount = totalItemAmount.sub(item.getTotalProratedPaymentPlan());
/*     */           }
/*     */           
/* 474 */           if (item.getTotalProratedFirstDayPaymentPlan() != null) {
/* 475 */             totalItemAmount = totalItemAmount.sub(item.getTotalProratedFirstDayPaymentPlan());
/*     */           }
/* 477 */           total = total.add(totalItemAmount);
/* 478 */           appliedMap.put(new Integer(apply.getSequence()), totalItemAmount);
/* 479 */           encontre = true;
/*     */         } 
/*     */       } 
/*     */     } 
/* 483 */     if (paymentAmount == null) {
/* 484 */       paymentAmount = ticket.getTotalBalance();
/*     */     }
/*     */     
/* 487 */     if (total.doubleValue() > paymentAmount.doubleValue()) {
/* 488 */       return paymentAmount;
/*     */     }
/* 490 */     return total;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private List orderPaymentPlanList(List paymentPlans, StoreLiverpoolOptions storeOptions) {
/* 501 */     List resultLivConf = new ArrayList();
/* 502 */     List resultPresupuestoDif = new ArrayList();
/* 503 */     List resultPagueHasta = new ArrayList();
/* 504 */     List resultMSI = new ArrayList();
/* 505 */     List resultPlanesFijo = new ArrayList();
/*     */     
/* 507 */     String descPresupuestoDif = storeOptions.getPaymentPlanPresDif();
/*     */     
/* 509 */     for (int i = 0; i < paymentPlans.size(); i++) {
/* 510 */       LiverpoolPaymentPlan liverpoolPaymentPlan = paymentPlans.get(i);
/* 511 */       if (!liverpoolPaymentPlan.getIsPromoPlan().booleanValue()) {
/*     */         
/* 513 */         resultLivConf.add(liverpoolPaymentPlan);
/* 514 */       } else if (liverpoolPaymentPlan.getPaymentPlanToShowDTO().getAccountPromo() != null && liverpoolPaymentPlan
/* 515 */         .getPaymentPlanToShowDTO().getAccountPromo().equals(descPresupuestoDif)) {
/*     */         
/* 517 */         resultPresupuestoDif.add(liverpoolPaymentPlan);
/* 518 */       } else if (Util.isPagueHastaPlan(liverpoolPaymentPlan.getPaymentPlanToShowDTO().getDisplayMessage(), liverpoolPaymentPlan
/* 519 */           .getPaymentPlanToShowDTO().getPrinterMessage())) {
/*     */         
/* 521 */         resultPagueHasta.add(liverpoolPaymentPlan);
/* 522 */       } else if (Util.isPlanesFijosPlan(liverpoolPaymentPlan.getPaymentPlanToShowDTO().getDisplayMessage(), liverpoolPaymentPlan
/* 523 */           .getPaymentPlanToShowDTO().getPrinterMessage())) {
/*     */         
/* 525 */         resultPlanesFijo.add(liverpoolPaymentPlan);
/*     */       
/*     */       }
/* 528 */       else if (liverpoolPaymentPlan.getTotalAmount() != null && liverpoolPaymentPlan
/* 529 */         .getTotalAmount().doubleValue() > 0.0D) {
/*     */         
/* 531 */         int findIndex = resultMSI.size();
/* 532 */         int menor = getMenorInstallment(liverpoolPaymentPlan);
/* 533 */         for (int j = 0; j < resultMSI.size(); j++) {
/* 534 */           LiverpoolPaymentPlan dtoAux = resultMSI.get(j);
/* 535 */           int menorAux = getMenorInstallment(dtoAux);
/* 536 */           if (menorAux > menor) {
/* 537 */             findIndex = j;
/*     */             
/*     */             break;
/*     */           } 
/*     */         } 
/* 542 */         if (findIndex == resultMSI.size()) {
/* 543 */           resultMSI.add(liverpoolPaymentPlan);
/*     */         } else {
/* 545 */           resultMSI.subList(0, findIndex).add(liverpoolPaymentPlan);
/*     */         } 
/*     */       } 
/*     */     } 
/*     */ 
/*     */     
/* 551 */     List result = new ArrayList();
/*     */     
/* 553 */     result.addAll(resultLivConf);
/* 554 */     result.addAll(resultPresupuestoDif);
/* 555 */     result.addAll(resultPagueHasta);
/* 556 */     result.addAll(resultPlanesFijo);
/* 557 */     result.addAll(resultMSI);
/*     */     
/* 559 */     return result;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private int getMenorInstallment(LiverpoolPaymentPlan liverpoolPaymentPlan) {
/* 568 */     int result = 999;
/* 569 */     for (int i = 0; i < liverpoolPaymentPlan.getInstallments().size(); i++) {
/* 570 */       InstallmentsDTO installmentDto = liverpoolPaymentPlan.getInstallments().get(i);
/* 571 */       if (result > installmentDto.getInstallments().intValue()) {
/* 572 */         result = installmentDto.getInstallments().intValue();
/*     */       }
/*     */     } 
/* 575 */     return result;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\CreateAndFilterCardPaymentPlanListRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */