/*      */ package com.synthesis.bridge.liverpool.bcore.business.rules.promo;
/*      */ import ar.com.retailsolutions.promo.client.IAttribute;
/*      */ import ar.com.retailsolutions.promo.client.IBenefit;
/*      */ import ar.com.retailsolutions.promo.client.IOption;
/*      */ import ar.com.retailsolutions.promo.client.IPromotion;
/*      */ import ar.com.retailsolutions.promo.client.IResponseLine;
/*      */ import ar.com.retailsolutions.promo.client.util.AttributeException;
/*      */ import ar.com.retailsolutions.promo.client.util.PromoClientException;
/*      */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*      */ import com.synthesis.bridge.bcore.business.rules.transactions.DiscountCalculationData;
/*      */ import com.synthesis.bridge.bcore.core.Context;
/*      */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*      */ import com.synthesis.bridge.bcore.daos.ITerminalDAO;
/*      */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*      */ import com.synthesis.bridge.bcore.entities.transactions.ItemTicket;
/*      */ import com.synthesis.bridge.bcore.entities.transactions.Ticket;
/*      */ import com.synthesis.bridge.bcore.entities.transactions.Transaction;
/*      */ import com.synthesis.bridge.bcore.i18n.Messages;
/*      */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*      */ import com.synthesis.bridge.liverpool.bcore.business.util.printer.vcl.FormatUtilsLiverpool;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.ItemsExtend;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.business.CrmCouponDilisa;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.business.CrmCouponInternet;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.business.CrmCouponItem;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.business.CrmCouponLoyalty;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.business.CrmCouponSiebel;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemLiverpool;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemTicketLiverpool;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.business.TipoCrm;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.promo.PaymentPlanBenefitDataLiverpool;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.promo.PaymentPlanProcessedLiverpool;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.promo.SuggestedParticipants;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.retailModel.TerminalLiverpool;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.ItemBenefitLiverpool;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.Warning;
/*      */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*      */ import java.util.ArrayList;
/*      */ import java.util.Arrays;
/*      */ import java.util.Calendar;
/*      */ import java.util.Collection;
/*      */ import java.util.HashMap;
/*      */ import java.util.Iterator;
/*      */ import java.util.List;
/*      */ import java.util.Map;
/*      */ import org.apache.log4j.Logger;
/*      */ 
/*      */ public class ApplyBenefitsLiverpoolRule extends ApplyBenefitsRule {
/*   51 */   private static final Logger logger = Logger.getLogger(ApplyBenefitsLiverpoolRule.class);
/*      */ 
/*      */   
/*      */   public String doIt(Context context) {
/*   55 */     (new ContextAssertions(context)).mandatory("session", OperatorSession.class)
/*   56 */       .mandatory("transaction", Ticket.class)
/*   57 */       .optional("storeOptions", StoreLiverpoolOptions.class)
/*   58 */       .optional("tentativePromotionsList", List.class);
/*      */     
/*   60 */     OperatorSession session = (OperatorSession)context.get("session");
/*      */     
/*   62 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*   63 */     ticket.clearPromotion();
/*   64 */     ticket.clearCoupons();
/*      */     
/*   66 */     List tentativePromotions = (List)context.get("tentativePromotionsList");
/*      */     
/*   68 */     ITerminalDAO terminalDao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/*      */     
/*   70 */     if (ticket.getAdditionalSubType() != null && ticket
/*   71 */       .getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_LIVERPOOL_XTEND)) {
/*   72 */       filterOptionsByXtendTransaction(session);
/*      */     }
/*      */ 
/*      */     
/*   76 */     List promoOptions = session.getPromoOptions();
/*      */     
/*   78 */     if (promoOptions != null && promoOptions.size() > 0) {
/*      */       
/*   80 */       Integer promoOptionSelected = (Integer)context.get("promoOptionSelected");
/*      */       
/*   82 */       if (promoOptionSelected != null) {
/*   83 */         if (promoOptionSelected.intValue() >= 0 && promoOptionSelected.intValue() < promoOptions.size()) {
/*   84 */           ticket.setPromoOptionSelected(promoOptionSelected);
/*      */         } else {
/*   86 */           ticket.setPromoOptionSelected(null);
/*      */         } 
/*   88 */         context.put("forceReloadPage", Boolean.TRUE);
/*      */       } 
/*      */       
/*   91 */       if (ticket.getPromoOptionSelected() == null || ticket
/*   92 */         .getPromoOptionSelected().intValue() >= promoOptions.size())
/*      */       {
/*      */ 
/*      */         
/*   96 */         ticket.setPromoOptionSelected(Integer.valueOf("0"));
/*      */       }
/*      */ 
/*      */ 
/*      */       
/*  101 */       if (tentativePromotions == null || tentativePromotions.size() == 0) {
/*  102 */         context.put("amountTentativeBenefit", DecimalNumber.ZERO);
/*      */       }
/*  104 */       IOption promoOption = promoOptions.get(ticket.getPromoOptionSelected().intValue());
/*      */ 
/*      */       
/*  107 */       initializeCrmRenditionCoupons(ticket);
/*      */       
/*  109 */       Iterator i = promoOption.getPromotions().iterator();
/*  110 */       while (i.hasNext()) {
/*  111 */         IPromotion promotion = i.next();
/*      */         
/*  113 */         Boolean tentative = Boolean.FALSE;
/*  114 */         if (tentativePromotions == null || !tentativePromotions.contains(promotion.getId())) {
/*      */           
/*  116 */           if (tentativePromotions == null) {
/*  117 */             logger.debug("No se procesó regla de tentativePromotions.");
/*      */           }
/*      */           
/*  120 */           processBenefits((Ticket)ticket, promotion, context);
/*      */         } else {
/*      */           
/*  123 */           tentative = Boolean.TRUE;
/*      */         } 
/*      */         
/*  126 */         if (promotion.getConditionParticipants() != null && promotion
/*  127 */           .getConditionParticipants().size() > 0) {
/*  128 */           evaluateParticipantsList(promotion, ticket, tentative, context);
/*      */         }
/*      */       } 
/*      */       
/*  132 */       evaluatePromoCoupon(promoOptions, ticket);
/*      */     } else {
/*  134 */       ticket.setPromoOptionSelected(null);
/*  135 */       if (ticket.isGravty() && context.get("couponGRAVTY") != null) {
/*  136 */         List warningListTmp = new ArrayList();
/*  137 */         if (context.get("warningList") != null) {
/*  138 */           warningListTmp = (List)context.get("warningList");
/*      */         }
/*  140 */         Warning warningTest = new Warning();
/*      */         
/*  142 */         warningTest.setMessage(Messages.get("message.gravty.skuNoAplica"));
/*  143 */         warningListTmp.add(warningTest);
/*  144 */         context.put("warningList", warningListTmp);
/*      */       } 
/*      */     } 
/*      */ 
/*      */     
/*  149 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*  150 */     List promoPaymentPlans = processPaymentPlansSale(ticket, storeOptions, context);
/*  151 */     ticket.setPromoPaymentPlans(promoPaymentPlans);
/*      */ 
/*      */     
/*  154 */     String terminalCode = (String)context.get("terminalCode");
/*      */     
/*  156 */     TerminalLiverpool terminal = (TerminalLiverpool)context.get("terminal");
/*      */     
/*  158 */     if (terminalCode != null && 
/*  159 */       terminal == null) {
/*  160 */       terminal = (TerminalLiverpool)terminalDao.findByTerminalCode(terminalCode);
/*      */     }
/*      */ 
/*      */ 
/*      */ 
/*      */     
/*  166 */     if (ticket.is(TransactionSubtypeLiverpool.SALE_LIVERPOOL_TRADE_IN)) {
/*  167 */       addBenefitTradeIn(ticket);
/*      */     }
/*      */ 
/*      */     
/*  171 */     ticket.setOptionsGroups((List)context.get("optionsGroupsList"));
/*      */     
/*  173 */     return null;
/*      */   }
/*      */ 
/*      */   
/*      */   private void initializeCrmRenditionCoupons(TicketLiverpool ticket) {
/*  178 */     List crmRenditionEnabledCoupons = ticket.getCrmRenditionCoupons();
/*  179 */     if (crmRenditionEnabledCoupons != null && !crmRenditionEnabledCoupons.isEmpty()) {
/*  180 */       for (Iterator it = crmRenditionEnabledCoupons.iterator(); it.hasNext(); ) {
/*  181 */         CrmCouponDilisa crmCouponDilisa = it.next();
/*  182 */         crmCouponDilisa.setConsumed(false);
/*      */       } 
/*      */     }
/*      */   }
/*      */   
/*      */   private void filterOptionsByXtendTransaction(OperatorSession session) {
/*  188 */     TicketLiverpool ticket = (TicketLiverpool)session.getSerializedTransaction().getTransaction();
/*  189 */     List promoOptions = session.getPromoOptions();
/*  190 */     if (promoOptions != null && !promoOptions.isEmpty()) {
/*  191 */       Iterator itOptions = promoOptions.iterator();
/*      */       
/*  193 */       while (itOptions.hasNext()) {
/*  194 */         IOption option = itOptions.next();
/*  195 */         List promotions = option.getPromotions();
/*  196 */         Iterator itPromotions = promotions.iterator();
/*      */         
/*  198 */         while (itPromotions.hasNext()) {
/*  199 */           IPromotion promotion = itPromotions.next();
/*  200 */           List benefits = promotion.getBenefits();
/*  201 */           Iterator itBenefits = benefits.iterator();
/*      */           
/*  203 */           while (itBenefits.hasNext()) {
/*  204 */             IBenefit benefit = itBenefits.next();
/*      */             
/*  206 */             if ((ticket.is(TransactionSubtypeLiverpool.SALE_LIVERPOOL_XTEND) && 
/*  207 */               !isXtendBenefit(benefit)) || (
/*      */               
/*  209 */               !ticket.is(TransactionSubtypeLiverpool.SALE_LIVERPOOL_XTEND) && 
/*  210 */               isXtendBenefit(benefit))) {
/*  211 */               itBenefits.remove();
/*      */             }
/*      */           } 
/*      */           
/*  215 */           if (ticket.is(TransactionSubtypeLiverpool.SALE_LIVERPOOL_XTEND) && promotion
/*  216 */             .getBenefits().size() != 2) {
/*  217 */             itPromotions.remove();
/*      */           }
/*      */         } 
/*  220 */         if (ticket.is(TransactionSubtypeLiverpool.SALE_LIVERPOOL_XTEND) && option
/*  221 */           .getPromotions().isEmpty()) {
/*  222 */           itOptions.remove();
/*      */         }
/*      */       } 
/*      */       
/*  226 */       if (ticket.is(TransactionSubtypeLiverpool.SALE_LIVERPOOL_XTEND)) {
/*  227 */         if (!promoOptions.isEmpty()) {
/*  228 */           List newOptions = new ArrayList();
/*  229 */           newOptions.add(promoOptions.get(0));
/*  230 */           session.setPromoOptions(newOptions);
/*      */         } else {
/*  232 */           throw BcBusinessExceptionFactory.create(11687);
/*      */         } 
/*      */       }
/*      */     } else {
/*      */       
/*  237 */       throw BcBusinessExceptionFactory.create(11687);
/*      */     } 
/*      */   }
/*      */   
/*      */   private boolean isXtendBenefit(IBenefit benefit) {
/*  242 */     boolean isXtendBenefit = false;
/*  243 */     Map map = new HashMap();
/*      */ 
/*      */ 
/*      */     
/*      */     try {
/*  248 */       for (int i = 0; i < benefit.getAttributesSize(); i++) {
/*  249 */         map.put(benefit.getAttributeValueByPosition(i).getName(), benefit.getAttributeValueByPosition(i).getValue());
/*      */       }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */       
/*  260 */       isXtendBenefit = (benefit.getBenefitType().equals("PaymentPlanBenefit") && map.get("account") != null && map.get("baseAmount") != null && map.get("printerMessage") != null && map.get("printerMessage").equals("LIVXTEND") && map.get("displayMessage") != null && map.get("displayMessage").equals("LIVXTEND") && map.get("account") != null && (map.get("account").equals("ExtendP1") || map.get("account").equals("ExtendP2")));
/*  261 */     } catch (PromoClientException e) {
/*  262 */       logger.error("Error while filtering promo options by transaction.", (Throwable)e);
/*      */     } 
/*  264 */     return isXtendBenefit;
/*      */   }
/*      */   
/*      */   protected void processBenefits(Ticket ticket, IPromotion promotion, Context context) {
/*  268 */     StoreLiverpoolOptions so = (StoreLiverpoolOptions)context.get("storeOptions");
/*  269 */     TicketLiverpool ticketLiverpool = (TicketLiverpool)ticket;
/*  270 */     List benefits = promotion.getBenefits();
/*  271 */     Iterator i = benefits.iterator();
/*  272 */     EvaluateCombos combos = new EvaluateCombos();
/*      */     
/*  274 */     while (i.hasNext()) {
/*  275 */       IBenefit benefit = i.next();
/*  276 */       String benefitType = benefit.getBenefitType();
/*      */       
/*      */       try {
/*  279 */         if (!ticketLiverpool.is(TransactionSubtypeLiverpool.SALE_LIVERPOOL_XTEND)) {
/*  280 */           if (benefitType.equals("PaymentPlanBenefit")) {
/*  281 */             ticket.getPromoPaymentPlans().add(benefit); continue;
/*  282 */           }  if (benefit.getBenefitType().equals("PercentageDiscount") || benefit
/*  283 */             .getBenefitType().equals("FixedDiscount") || benefit
/*  284 */             .getBenefitType().equals("NewPrice")) {
/*  285 */             addMonetaryBenefit(benefit, ticket, promotion, context, combos); continue;
/*  286 */           }  if (benefitType.equals("GiftBenefit")) {
/*  287 */             ticket.getPromoGifts().add(benefit); continue;
/*  288 */           }  if (benefitType.equals("CouponBenefit")) {
/*  289 */             addCouponBenefit(benefit, (TicketLiverpool)ticket, promotion.getConditionParticipants(), so); continue;
/*  290 */           }  if ((benefitType.equals("FactorLoyaltyBenefit") || benefitType.equals("LoyaltyBenefit")) && 
/*  291 */             !((TicketLiverpool)ticket).isDilisaCorporated()) {
/*  292 */             addLoyaltyBenefit(benefit, ticket, promotion); continue;
/*  293 */           }  if (benefitType.equals("PercentLoyaltyBenefit")) {
/*  294 */             addLoyaltyBenefit(benefit, ticket, promotion); continue;
/*  295 */           }  if (benefitType.equals("CouponFixedDiscount")) {
/*  296 */             addCouponMonetaryBenefit(benefit, ticket, promotion, context); continue;
/*  297 */           }  if (benefitType.equals("TenderDiscountBenefit"))
/*  298 */             addTenderBenefit(benefit, ticket, promotion, context);  continue;
/*      */         } 
/*  300 */         if (ticketLiverpool.allowsXtendBenefits()) {
/*  301 */           processBenefitsExtends(ticket, benefit, so);
/*      */         }
/*  303 */       } catch (PromoClientException e) {
/*  304 */         logger.error(e, (Throwable)e);
/*      */       } 
/*      */     } 
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   protected void addCouponBenefit(IBenefit benefit, TicketLiverpool ticket, List conditionParticipants, StoreLiverpoolOptions so) {
/*  313 */     String subtype = "";
/*      */     try {
/*  315 */       subtype = benefit.getAttributeValueByName("subtype").getValue();
/*  316 */     } catch (Exception exception) {}
/*      */ 
/*      */ 
/*      */ 
/*      */     
/*  321 */     String displayMessage = "";
/*      */     try {
/*  323 */       displayMessage = benefit.getAttributeValueByName("displayMessage").getValue();
/*  324 */       logger.debug("helper in displayMessage: " + displayMessage);
/*  325 */     } catch (Exception exception) {}
/*      */ 
/*      */ 
/*      */ 
/*      */     
/*  330 */     String printerMessage = "";
/*      */     try {
/*  332 */       printerMessage = benefit.getAttributeValueByName("printerMessage").getValue();
/*  333 */     } catch (Exception exception) {}
/*      */ 
/*      */ 
/*      */ 
/*      */     
/*  338 */     String qty = "0.000";
/*      */     try {
/*  340 */       qty = benefit.getAttributeValueByName("qty").getValue();
/*  341 */     } catch (Exception exception) {}
/*      */ 
/*      */ 
/*      */ 
/*      */     
/*  346 */     String validityDays = "0";
/*      */     try {
/*  348 */       validityDays = benefit.getAttributeValueByName("validity-days").getValue();
/*  349 */     } catch (Exception exception) {}
/*      */ 
/*      */ 
/*      */ 
/*      */     
/*  354 */     String couponId = "";
/*      */     try {
/*  356 */       couponId = benefit.getAttributeValueByName("couponId").getValue();
/*  357 */     } catch (Exception exception) {}
/*      */ 
/*      */ 
/*      */     
/*  361 */     if (subtype.equalsIgnoreCase("NEXTOFFER-DILISA")) {
/*      */       
/*  363 */       CrmCouponDilisa crmCouponDilisa = new CrmCouponDilisa();
/*  364 */       crmCouponDilisa.setDisplayMessage(displayMessage);
/*  365 */       crmCouponDilisa.setCouponQty(qty);
/*  366 */       crmCouponDilisa.setValidDays(validityDays);
/*  367 */       crmCouponDilisa.setPrintMessage(printerMessage);
/*  368 */       crmCouponDilisa.setCouponId(couponId);
/*  369 */       if (so.isShowExtendedRepresentation()) {
/*  370 */         crmCouponDilisa.setDinamycMessageCoupon(new DinamycMessageCoupon(printerMessage));
/*      */       }
/*  372 */       ticket.addCrmDilisaPromotions(crmCouponDilisa);
/*      */       
/*  374 */       if (Integer.parseInt(validityDays) > ticket.getCrmCouponValidDays()) {
/*  375 */         ticket.setCrmCouponValidDays(Integer.parseInt(validityDays));
/*      */       }
/*      */     }
/*  378 */     else if (subtype.equalsIgnoreCase("NEXTOFFER-ITEM")) {
/*      */       
/*  380 */       CrmCouponItem crmCouponItem = new CrmCouponItem();
/*  381 */       crmCouponItem.setDisplayMessage(displayMessage);
/*  382 */       crmCouponItem.setCouponQty(qty);
/*      */       
/*  384 */       List appliedLines = benefit.getAppliedLines();
/*  385 */       if (appliedLines != null && appliedLines.size() > 0) {
/*  386 */         Iterator it = appliedLines.iterator();
/*  387 */         IResponseLine line = null;
/*  388 */         while (it.hasNext()) {
/*  389 */           line = it.next();
/*      */           
/*  391 */           ItemTicket itemTicket = ticket.getItemTicket(line.getSequence());
/*  392 */           if (itemTicket != null) {
/*  393 */             Double price = Double.valueOf(itemTicket.getExtendedPrice().toString());
/*  394 */             if (crmCouponItem.getHighestItemPrice().doubleValue() < price.doubleValue()) {
/*  395 */               crmCouponItem.setHighestItemPrice(price);
/*      */             }
/*      */           } 
/*      */         } 
/*  399 */         ticket.addCrmItemPromotions(crmCouponItem);
/*      */       } 
/*  401 */     } else if (subtype.equalsIgnoreCase("NEXTOFFER-CRM-SIEBEL")) {
/*      */       
/*  403 */       CrmCouponSiebel crmCouponSiebel = new CrmCouponSiebel();
/*  404 */       crmCouponSiebel.setDisplayMessage(displayMessage);
/*  405 */       crmCouponSiebel.setCouponQty(qty);
/*  406 */       crmCouponSiebel.setValidDays(validityDays);
/*  407 */       crmCouponSiebel.setPrintMessage(printerMessage);
/*  408 */       crmCouponSiebel.setCouponId(couponId);
/*      */       
/*  410 */       String idOferta = getIdCamañaCrm(conditionParticipants);
/*  411 */       crmCouponSiebel.setIdOferta(idOferta);
/*      */       
/*  413 */       ticket.addCrmSiebelPromotions(crmCouponSiebel);
/*      */       
/*  415 */       if (Integer.parseInt(validityDays) > ticket.getCrmCouponValidDays()) {
/*  416 */         ticket.setCrmCouponValidDays(Integer.parseInt(validityDays));
/*      */       }
/*      */     }
/*  419 */     else if (subtype.equalsIgnoreCase("NEXTOFFER-CRM-LOYALTY")) {
/*      */       
/*  421 */       CrmCouponLoyalty crmCouponLoyalty = new CrmCouponLoyalty();
/*  422 */       crmCouponLoyalty.setDisplayMessage(displayMessage);
/*  423 */       crmCouponLoyalty.setCouponQty(qty);
/*  424 */       crmCouponLoyalty.setValidDays(validityDays);
/*  425 */       crmCouponLoyalty.setPrintMessage(printerMessage);
/*  426 */       crmCouponLoyalty.setCouponId(couponId);
/*      */       
/*  428 */       String productNumber = getIdCamañaCrm(conditionParticipants);
/*  429 */       crmCouponLoyalty.setProductNumber(productNumber);
/*      */       
/*  431 */       ticket.addCrmLoyaltyPromotions(crmCouponLoyalty);
/*      */       
/*  433 */       if (Integer.parseInt(validityDays) > ticket.getCrmCouponValidDays()) {
/*  434 */         ticket.setCrmCouponValidDays(Integer.parseInt(validityDays));
/*      */       }
/*      */     }
/*      */     else {
/*      */       
/*  439 */       List tipoCrmList = so.getCrm();
/*  440 */       if (tipoCrmList != null && tipoCrmList.size() > 0) {
/*      */         
/*  442 */         Iterator iTipoCrm = tipoCrmList.iterator();
/*  443 */         while (iTipoCrm.hasNext()) {
/*  444 */           TipoCrm tipoCrm = iTipoCrm.next();
/*  445 */           if (subtype.equalsIgnoreCase("CRM-" + tipoCrm.getId())) {
/*  446 */             CrmCouponInternet crmCouponInternet = new CrmCouponInternet();
/*  447 */             crmCouponInternet.setDisplayMessage(displayMessage);
/*  448 */             crmCouponInternet.setPrintMessage(printerMessage);
/*  449 */             ticket.addCrmInternetPromotions(crmCouponInternet);
/*      */             break;
/*      */           } 
/*      */         } 
/*      */       } 
/*      */     } 
/*      */   }
/*      */ 
/*      */ 
/*      */   
/*      */   private boolean isChangedEmployeeDiscount(Ticket ticket, Context context) throws PromoClientException {
/*  460 */     TicketLiverpool ticketLiverpool = (TicketLiverpool)context.get("transaction");
/*  461 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*  462 */     OperatorSession session = (OperatorSession)context.get("session");
/*      */     
/*  464 */     boolean isStoreAutomaticDiscount = Util.isStoreAutomaticDiscount(storeOptions, ticketLiverpool);
/*  465 */     if (!isStoreAutomaticDiscount || (ticketLiverpool != null && !ticketLiverpool.isEmployeeTransaction())) return false;
/*      */ 
/*      */     
/*  468 */     List promoOptions = session.getPromoOptions();
/*  469 */     IOption promoOption = promoOptions.get(ticket.getPromoOptionSelected().intValue());
/*  470 */     List promotions = promoOption.getPromotions();
/*  471 */     Iterator i = promotions.iterator();
/*  472 */     while (i.hasNext()) {
/*  473 */       IPromotion promotion = i.next();
/*  474 */       List benefits = promotion.getBenefits();
/*  475 */       Iterator j = benefits.iterator();
/*  476 */       while (j.hasNext()) {
/*  477 */         IBenefit benefit = j.next();
/*  478 */         String benefitType = benefit.getBenefitType();
/*  479 */         if (benefit.getBenefitType().equals("PercentageDiscount") || benefit
/*  480 */           .getBenefitType().equals("FixedDiscount") || benefit
/*  481 */           .getBenefitType().equals("NewPrice")) {
/*  482 */           Iterator l = benefit.getAppliedLines().iterator();
/*  483 */           while (l.hasNext()) {
/*  484 */             IResponseLine responseLine = l.next();
/*      */             try {
/*  486 */               String promoId = promotion.getId();
/*  487 */               ItemBenefitLiverpool itemBenefitLiverpool = new ItemBenefitLiverpool(promoId, benefit, responseLine);
/*  488 */               if (!Util.isBenefitEmploye(itemBenefitLiverpool.getTlogMessage(), "label.list.promo", "CASA")) {
/*  489 */                 logger.debug("itemBenefit.getTlogMessage():" + itemBenefitLiverpool.getTlogMessage());
/*  490 */                 return false;
/*      */               } 
/*  492 */             } catch (Exception e) {
/*  493 */               return false;
/*      */             } 
/*      */           }  continue;
/*  496 */         }  if (benefitType.equals("PaymentPlanBenefit")) {
/*      */           try {
/*  498 */             int planId = 0;
/*  499 */             if (benefit.getAttributeValueByName("planId") != null)
/*      */             {
/*  501 */               planId = Integer.valueOf(benefit.getAttributeValueByName("planId").getValue()).intValue();
/*      */             }
/*      */             
/*  504 */             if (planId != 0 && planId != 885 && planId != 886 && planId != 78) {
/*  505 */               logger.debug("planId :" + planId);
/*  506 */               return false;
/*      */             }
/*      */           
/*  509 */           } catch (Exception e) {
/*  510 */             return false;
/*      */           } 
/*      */         }
/*      */       } 
/*      */     } 
/*  515 */     return true;
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   private String getIdCamañaCrm(List conditionParticipants) {
/*  523 */     String idCampañaCrm = "0";
/*      */     
/*  525 */     if (conditionParticipants != null && conditionParticipants.size() > 0) {
/*  526 */       Iterator i = conditionParticipants.iterator();
/*  527 */       while (i.hasNext()) {
/*  528 */         IResponseLine line = i.next();
/*  529 */         String lineType = line.getLineType();
/*  530 */         if (lineType.equalsIgnoreCase("event")) {
/*      */           try {
/*  532 */             String id = (String)line.getAttributeValueByName("id");
/*  533 */             idCampañaCrm = id;
/*  534 */           } catch (PromoClientException e) {
/*  535 */             logger.error("Error getAttributeValueByName id Coupon:" + e, (Throwable)e);
/*      */           } 
/*      */         }
/*      */       } 
/*      */     } 
/*      */     
/*  541 */     return idCampañaCrm;
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   protected void addMonetaryBenefit(IBenefit benefit, Ticket ticket, IPromotion promotion, Context context, EvaluateCombos combos) throws PromoClientException {
/*  553 */     TicketLiverpool ticketLiverpool = (TicketLiverpool)ticket;
/*  554 */     String promoId = promotion.getId();
/*      */     
/*  556 */     DecimalNumber totalPromo = (ticket.getPromoDiscountTotal() != null) ? ticket.getPromoDiscountTotal() : DecimalNumber.ZERO;
/*      */ 
/*      */     
/*  559 */     DecimalNumber promoDiscountableTotal = (ticket.getPromoDiscountTotal() != null) ? ticket.getPromoDiscountableTotal() : DecimalNumber.ZERO;
/*  560 */     Iterator j = benefit.getAppliedLines().iterator();
/*  561 */     boolean applyChangeEmployeeDiscount = isChangedEmployeeDiscount(ticket, context);
/*      */     
/*  563 */     DecimalNumber amountTentativeBenefit = DecimalNumber.ZERO;
/*  564 */     if (context.get("amountTentativeBenefit") != null) {
/*  565 */       amountTentativeBenefit = (DecimalNumber)context.get("amountTentativeBenefit");
/*      */     }
/*  567 */     logger.debug("applyChangeEmployeeDiscount:" + applyChangeEmployeeDiscount);
/*      */     
/*  569 */     ITerminalDAO terminalDao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/*  570 */     boolean isKiosko = Util.isKioskoTerminal(context, terminalDao);
/*      */     
/*  572 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*  573 */     String assuranceDptos = (storeOptions != null) ? storeOptions.getAssuranceDptos() : null;
/*      */     
/*  575 */     while (j.hasNext()) {
/*  576 */       IResponseLine responseLine = j.next();
/*  577 */       ItemTicketLiverpool itemTicket = (ItemTicketLiverpool)ticket.getItemTicket(responseLine.getSequence());
/*      */       
/*  579 */       if (itemTicket == null || itemTicket.getPromoOptionSelected() != null || 
/*  580 */         itemTicket.isItemSeguro()) {
/*      */         continue;
/*      */       }
/*      */ 
/*      */       
/*      */       try {
/*  586 */         ItemBenefitLiverpool itemBenefitLiverpool = new ItemBenefitLiverpool(promoId, benefit, responseLine);
/*      */ 
/*      */         
/*  589 */         if (benefit.getBenefitType().equals("PercentageDiscount") || benefit.getBenefitType().equals("FixedDiscount") || benefit
/*  590 */           .getBenefitType().equals("NewPrice")) {
/*  591 */           DecimalNumber itemNetPrice = getItemGrossPrice(itemTicket).sub(getItemDiscounts(itemTicket));
/*  592 */           DecimalNumber currentDiscount = getCurrentDiscount(responseLine);
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */           
/*  614 */           if (currentDiscount.greater(itemNetPrice)) {
/*  615 */             logger.debug("currentDiscount.greater(itemNetPrice)");
/*  616 */             logger.debug("CurrentDiscount: " + currentDiscount + " itemNetPrice: " + itemNetPrice);
/*      */ 
/*      */             
/*      */             continue;
/*      */           } 
/*      */         } 
/*      */         
/*  623 */         if (itemTicket == null || itemTicket.isAnnulled() || itemTicket.getAnnulledBy() != null || itemTicket
/*  624 */           .isHasAmountDefault() || itemTicket.isVoidFlag() || itemTicket.isVoiding() || (itemTicket
/*  625 */           .getVoidedItems() != null && itemTicket.getVoidedItems().size() > 0)) {
/*  626 */           logger.debug("itemTicket.isAnnulled() || itemTicket.getAnnulledBy()");
/*  627 */           logger.debug("itemTicket.isAnnulled(): " + itemTicket.isAnnulled() + " itemTicket.getAnnulledBy(): " + itemTicket.getAnnulledBy() + " itemTicket.isHasAmountDefault(): " + itemTicket
/*  628 */               .isHasAmountDefault() + " itemTicket.isVoidFlag(): " + itemTicket.isVoidFlag() + " itemTicket.isVoiding(): " + itemTicket
/*  629 */               .isVoiding() + " itemTicket.getVoidedItems(): " + itemTicket.getVoidedItems() + " itemTicket.getVoidedItems().size(): " + itemTicket
/*  630 */               .getVoidedItems().size());
/*      */           
/*      */           continue;
/*      */         } 
/*  634 */         DecimalNumber promoDiscount = itemBenefitLiverpool.getValue();
/*      */         
/*  636 */         if (itemTicket != null) {
/*  637 */           if (itemTicket.getItem() != null) {
/*      */ 
/*      */             
/*  640 */             if (itemTicket.getItem().getParent() != null && 
/*  641 */               Util.isBenefitEmploye(itemBenefitLiverpool.getTlogMessage(), "label.list.promo", "CASA")) {
/*  642 */               logger.debug("itemBenefit.getTlogMessage().equalsIgnoreCase(ConstantsLiverpool.CASA)");
/*  643 */               logger.debug("itemTicket.getItem().getParent(): " + itemTicket.getItem().getParent() + " itemBenefit.getTlogMessage().equalsIgnoreCase(ConstantsLiverpool.CASA): " + Util.isBenefitEmploye(itemBenefitLiverpool.getTlogMessage(), "label.list.promo", "CASA"));
/*      */ 
/*      */               
/*      */               continue;
/*      */             } 
/*      */             
/*  649 */             if (itemTicket.getItem().getPrice() != null && itemBenefitLiverpool.getNewPrice() != null) {
/*  650 */               if (itemTicket.getItem().getPrice().less(itemBenefitLiverpool.getNewPrice())) {
/*  651 */                 logger.debug("itemTicket.getItem().getPrice().less(itemBenefit.getNewPrice())");
/*  652 */                 logger.debug("itemTicket.getItem().getPrice(): " + itemTicket.getItem().getPrice() + " itemBenefit.getNewPrice(): " + itemBenefitLiverpool.getNewPrice());
/*      */                 continue;
/*      */               } 
/*  655 */             } else if (itemTicket.getExtendedPrice() != null && 
/*  656 */               itemTicket.getExtendedPrice().less(promoDiscount)) {
/*  657 */               logger.debug("itemTicket.getExtendedPrice().less(promoDiscount)");
/*  658 */               logger.debug("itemTicket.getExtendedPrice(): " + itemTicket.getExtendedPrice() + " promoDiscount: " + promoDiscount);
/*      */               
/*      */               continue;
/*      */             } 
/*      */           } 
/*      */           
/*  664 */           if (itemTicket.getPromocionesTemporales() == null) {
/*  665 */             itemTicket.setPromocionesTemporales(new ArrayList());
/*      */           }
/*      */           
/*  668 */           if (itemBenefitLiverpool.getBenefitType().equals("PercentageDiscount")) {
/*  669 */             itemBenefitLiverpool.setDisplayMessage(itemBenefitLiverpool
/*  670 */                 .getDisplayMessage() + " %" + itemBenefitLiverpool.getDiscountPercentage().intValue());
/*  671 */             itemBenefitLiverpool.setPrinterMessage(itemBenefitLiverpool
/*  672 */                 .getPrinterMessage() + " % " + itemBenefitLiverpool.getDiscountPercentage());
/*      */           } 
/*      */           
/*  675 */           itemTicket.getPromocionesTemporales().add(itemBenefitLiverpool);
/*      */ 
/*      */           
/*  678 */           if ((itemTicket.isReturned() && itemTicket.isVoiding()) || (
/*  679 */             !itemTicket.isReturned() && !itemTicket.isVoiding()))
/*      */           {
/*      */             
/*  682 */             promoDiscount = promoDiscount.negate();
/*      */           }
/*      */ 
/*      */ 
/*      */           
/*  687 */           if (itemBenefitLiverpool.getDiscountPercentage() != null && 
/*  688 */             Util.isBenefitEmploye(itemBenefitLiverpool.getTlogMessage(), "label.list.promo", "CASA")) {
/*  689 */             ticketLiverpool.setTotalCasaDiscount(ticketLiverpool.getTotalCasaDiscount().add(promoDiscount));
/*      */           } else {
/*  691 */             ticketLiverpool.setTotalPromoDiscountToShow(ticketLiverpool
/*  692 */                 .getTotalPromoDiscountToShow().add(promoDiscount));
/*      */           } 
/*      */           
/*  695 */           boolean discountable = isKiosko ? itemTicket.isDiscountableSBB() : itemTicket.isDiscountable();
/*      */ 
/*      */           
/*  698 */           if (ticketLiverpool.isEmployeeTransaction() && (
/*  699 */             !Util.isBenefitEmploye(itemBenefitLiverpool.getTlogMessage(), "label.list.promo", "CASA") || (itemTicket
/*      */ 
/*      */             
/*  702 */             .getDiscounts() != null && itemTicket.getDiscounts().size() > 0))) {
/*      */             
/*  704 */             if (applyChangeEmployeeDiscount && !discountable && 
/*  705 */               Util.isBenefitEmploye(benefit.getAttributeValueByName("TLOGMessage").getValue(), "label.list.promo", "CASA")) {
/*      */ 
/*      */               
/*  708 */               itemTicket.setDiscountable(false);
/*      */             } else {
/*  710 */               itemTicket.setDiscountable(true);
/*      */             } 
/*  712 */             itemTicket.setMustSendToPromo(true);
/*      */           } 
/*      */ 
/*      */           
/*  716 */           if (ticketLiverpool.isEmployeeTransaction() && 
/*  717 */             Util.isBenefitEmploye(itemBenefitLiverpool.getTlogMessage(), "label.list.promo", "CASA")) {
/*  718 */             itemTicket.setHasCasaDiscount(true);
/*      */           }
/*  720 */           if (ticketLiverpool.isGravty() && itemBenefitLiverpool.getTlogMessage().equals("LEALTAD")) {
/*  721 */             itemTicket.setColorLinesGravity(true);
/*      */           }
/*      */           
/*  724 */           itemTicket.setDiscountPromoTotal(itemTicket.getDiscountPromoTotal().add(promoDiscount));
/*      */ 
/*      */           
/*  727 */           if (validateTentativeBenefits(promotion)) {
/*  728 */             amountTentativeBenefit = amountTentativeBenefit.add(promoDiscount);
/*      */           }
/*      */           
/*  731 */           totalPromo = totalPromo.add(promoDiscount);
/*  732 */           if (!itemTicket.getItem().getDiscountsNotAllowed().booleanValue()) {
/*  733 */             promoDiscountableTotal = promoDiscountableTotal.add(promoDiscount);
/*      */           }
/*      */         } 
/*  736 */       } catch (PromoClientException e) {
/*  737 */         logger.error(e.getMessage(), (Throwable)e);
/*      */       } 
/*      */     } 
/*      */     
/*  741 */     ticket.setPromoDiscountTotal(totalPromo.isNegative() ? totalPromo : totalPromo.negate());
/*  742 */     ticket.setPromoDiscountableTotal(promoDiscountableTotal);
/*  743 */     context.put("amountTentativeBenefit", amountTentativeBenefit);
/*      */   }
/*      */ 
/*      */   
/*      */   private DecimalNumber getItemGrossPrice(ItemTicketLiverpool itemTicket) {
/*  748 */     if (itemTicket != null && itemTicket.getItem() != null) {
/*  749 */       ItemLiverpool itemLiverpool = (ItemLiverpool)itemTicket.getItem();
/*  750 */       if (itemLiverpool.isRequiredWeight()) {
/*  751 */         return itemTicket.getRegularUnitPrice().mul(itemTicket.getMagnitude());
/*      */       }
/*      */     } 
/*  754 */     return itemTicket.getRegularUnitPrice().mul(itemTicket.getQuantity());
/*      */   }
/*      */   
/*      */   private DecimalNumber getItemDiscounts(ItemTicketLiverpool itemTicket) {
/*  758 */     DecimalNumber totalDiscounts = itemTicket.getDiscountTotal().abs();
/*  759 */     DecimalNumber prorratedItemDiscounts = itemTicket.getProrratedTxDiscount().abs();
/*  760 */     DecimalNumber promoTotalDiscounts = itemTicket.getDiscountPromoTotal().abs();
/*  761 */     return totalDiscounts.add(prorratedItemDiscounts).add(promoTotalDiscounts);
/*      */   }
/*      */   
/*      */   private DecimalNumber getCurrentDiscount(IResponseLine responseLine) {
/*      */     try {
/*  766 */       return new DecimalNumber((String)responseLine.getAttributeValueByName("value"));
/*      */     }
/*  768 */     catch (PromoClientException e) {
/*  769 */       logger.error(e.getMessage(), (Throwable)e);
/*  770 */       return DecimalNumber.ZERO;
/*      */     } 
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   private List processPaymentPlansSale(TicketLiverpool ticket, StoreLiverpoolOptions storeOptions, Context context) {
/*  782 */     List promoPaymentPlans = ticket.getPromoPaymentPlans();
/*  783 */     Iterator paymentPlansIt = promoPaymentPlans.iterator();
/*  784 */     Map plansMap = new HashMap();
/*      */     
/*  786 */     while (paymentPlansIt.hasNext()) {
/*      */       
/*  788 */       IBenefit benefit = paymentPlansIt.next();
/*      */       
/*      */       try {
/*  791 */         String planID = "";
/*      */         
/*  793 */         String planName = "";
/*  794 */         if (benefit.getAttributeValueByName("planName") != null) {
/*  795 */           planName = benefit.getAttributeValueByName("planName").getValue();
/*      */         }
/*      */ 
/*      */         
/*  799 */         String bankName = "";
/*  800 */         if (benefit.getAttributeValueByName("bank") != null) {
/*  801 */           bankName = benefit.getAttributeValueByName("bank").getValue();
/*      */         }
/*      */ 
/*      */         
/*  805 */         String installments = "";
/*  806 */         List installmentsList = new ArrayList();
/*  807 */         if (benefit.getAttributeValueByName("installments") != null) {
/*  808 */           installments = benefit.getAttributeValueByName("installments").getValue();
/*  809 */           String[] installmentsArr = installments.split(",");
/*  810 */           for (int i = 0; i < installmentsArr.length; i++) {
/*  811 */             installmentsList.add(installmentsArr[i]);
/*      */           }
/*      */         } 
/*      */ 
/*      */         
/*  816 */         String tender = "";
/*  817 */         if (benefit.getAttributeValueByName("tender") != null) {
/*  818 */           tender = benefit.getAttributeValueByName("tender").getValue();
/*      */         }
/*      */ 
/*      */         
/*  822 */         String prefixes = "";
/*      */         try {
/*  824 */           IAttribute prefixAtrr = benefit.getAttributeValueByName("prefix");
/*  825 */           if (prefixAtrr != null) {
/*  826 */             prefixes = prefixAtrr.getValue();
/*      */           }
/*  828 */         } catch (AttributeException attributeException) {}
/*      */ 
/*      */ 
/*      */         
/*  832 */         String excludedPrefixes = "";
/*      */         
/*      */         try {
/*  835 */           IAttribute excludedPrefixAtrr = benefit.getAttributeValueByName("excludedPrefix");
/*  836 */           if (excludedPrefixAtrr != null) {
/*  837 */             excludedPrefixes = excludedPrefixAtrr.getValue();
/*      */           }
/*  839 */         } catch (AttributeException attributeException) {}
/*      */ 
/*      */ 
/*      */ 
/*      */         
/*  844 */         DecimalNumber minLimit = new DecimalNumber(DecimalNumber.ZERO);
/*      */         
/*      */         try {
/*  847 */           IAttribute minLimitAttr = benefit.getAttributeValueByName("minLimit");
/*  848 */           if (minLimitAttr != null) {
/*  849 */             minLimit = new DecimalNumber(minLimitAttr.getValue());
/*      */           }
/*  851 */         } catch (AttributeException attributeException) {}
/*      */ 
/*      */ 
/*      */ 
/*      */         
/*  856 */         int planId = 0;
/*  857 */         if (benefit.getAttributeValueByName("planId") != null)
/*      */         {
/*  859 */           planId = Integer.valueOf(benefit.getAttributeValueByName("planId").getValue()).intValue();
/*      */         }
/*      */ 
/*      */         
/*  863 */         DecimalNumber baseAmount = DecimalNumber.ZERO;
/*  864 */         if (benefit.getAttributeValueByName("baseAmount") != null)
/*      */         {
/*  866 */           baseAmount = new DecimalNumber(benefit.getAttributeValueByName("baseAmount").getValue());
/*      */         }
/*      */ 
/*      */         
/*  870 */         String printerMsg = "";
/*  871 */         if (benefit.getAttributeValueByName("printerMessage") != null && benefit
/*  872 */           .getAttributeValueByName("printerMessage").getValue() != null) {
/*  873 */           printerMsg = benefit.getAttributeValueByName("printerMessage").getValue();
/*  874 */           printerMsg = printerMsg.toUpperCase();
/*      */         } 
/*      */ 
/*      */         
/*  878 */         String displayMsg = "";
/*  879 */         if (benefit.getAttributeValueByName("displayMessage") != null) {
/*  880 */           displayMsg = benefit.getAttributeValueByName("displayMessage").getValue();
/*  881 */           displayMsg = displayMsg.toUpperCase();
/*      */         } 
/*      */ 
/*      */ 
/*      */         
/*  886 */         String accountPromo = "";
/*  887 */         if (benefit.getAttributeValueByName("account") != null) {
/*  888 */           accountPromo = benefit.getAttributeValueByName("account").getValue();
/*      */         }
/*  890 */         String tlogMsg = "";
/*  891 */         if (benefit.getAttributeValueByName("TLOGMessage") != null) {
/*  892 */           tlogMsg = benefit.getAttributeValueByName("TLOGMessage").getValue();
/*      */         }
/*      */         
/*  895 */         if (!Util.isAllowedPromoId(context, planId) && 
/*  896 */           !ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_LIVERPOOL_XTEND) && 
/*  897 */           displayMsg.indexOf("PAGUE HASTA") < 0 && printerMsg
/*  898 */           .indexOf("PAGUE EN") < 0 && displayMsg
/*  899 */           .indexOf("PAGOS FIJOS") < 0) {
/*      */ 
/*      */ 
/*      */           
/*  903 */           String diferido = "Diferido";
/*  904 */           if (storeOptions != null && storeOptions.getPaymentPlanPresDif() != null) {
/*  905 */             diferido = storeOptions.getPaymentPlanPresDif();
/*      */           }
/*  907 */           if (!accountPromo.equals(diferido)) {
/*      */             continue;
/*      */           }
/*      */         } 
/*      */ 
/*      */ 
/*      */         
/*  914 */         if (Util.validateTender(tender)) {
/*  915 */           List planSkipMis = Util.planSkipMis(context, planId, installments);
/*  916 */           if (planSkipMis != null && planSkipMis.size() != 0) {
/*      */             
/*  918 */             String cuota = planSkipMis.get(0);
/*      */             
/*  920 */             String skip = planSkipMis.get(1);
/*      */             
/*  922 */             Calendar calendar = Calendar.getInstance();
/*  923 */             int monthInt = calendar.get(2) + 1;
/*  924 */             int monthSkip = monthInt + Integer.parseInt(skip);
/*  925 */             if (monthSkip > 12) {
/*  926 */               monthSkip -= 12;
/*      */             }
/*      */             
/*  929 */             String month = Date2StringUtil.getMonthEsp(monthSkip).toUpperCase();
/*  930 */             logger.debug("planName del Mapa: " + planName + " paymentplanid:" + planId + " installments:" + installments);
/*  931 */             planName = Util.generatePrinterMsg(month, cuota);
/*  932 */             printerMsg = Util.generatePrinterMsg(month, cuota);
/*  933 */             logger.debug("planName Modificado: " + planName + " planID: " + planID + installments + " Cuouta: " + cuota + " SKIP: " + skip);
/*      */           } 
/*      */         } 
/*      */         
/*  937 */         String planBankKey = planName + " " + bankName;
/*      */         
/*  939 */         PaymentPlanBenefitDataLiverpool plan = new PaymentPlanBenefitDataLiverpool();
/*      */         
/*  941 */         plan.setPlanId(new Integer(planId));
/*  942 */         plan.setTender(tender);
/*  943 */         plan.setPrefixes(prefixes);
/*  944 */         plan.setExcludedPrefixes(excludedPrefixes);
/*  945 */         plan.setAccount(accountPromo);
/*  946 */         plan.setDisplayMessage(displayMsg);
/*  947 */         plan.setInstallments(installments);
/*  948 */         plan.setMinLimit(minLimit.toString());
/*  949 */         plan.setPlanName(planName);
/*  950 */         plan.setAppliedLines(benefit.getAppliedLines());
/*  951 */         plan.setPrinterMsg(printerMsg);
/*  952 */         plan.setTlogMsg(tlogMsg);
/*  953 */         plan.setBank(bankName);
/*  954 */         plan.setFinancingPlan(Boolean.valueOf(isFinancingPlans(tlogMsg)));
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */         
/*  963 */         PaymentPlanProcessedLiverpool paymentPlanLiverpool = (PaymentPlanProcessedLiverpool)plansMap.get(planBankKey);
/*      */         
/*  965 */         if (paymentPlanLiverpool != null) {
/*      */ 
/*      */           
/*  968 */           Iterator iApply = benefit.getAppliedLines().iterator();
/*  969 */           while (iApply.hasNext()) {
/*  970 */             IResponseLine apply = iApply.next();
/*  971 */             Integer seq = new Integer(apply.getSequence());
/*  972 */             if (!paymentPlanLiverpool.getSequences().contains(seq)) {
/*  973 */               DecimalNumber acumBaseAmount = paymentPlanLiverpool.getBaseAmount();
/*  974 */               DecimalNumber xprice = DecimalNumber.ZERO;
/*  975 */               if (apply.getAttributeValueByName("xprice") != null)
/*      */               {
/*  977 */                 xprice = new DecimalNumber(apply.getAttributeValueByName("xprice").toString());
/*      */               }
/*  979 */               acumBaseAmount = acumBaseAmount.add(xprice);
/*  980 */               paymentPlanLiverpool.setBaseAmount(acumBaseAmount);
/*  981 */               ItemTicketLiverpool itemTicket = (ItemTicketLiverpool)ticket.getItemTicket(seq.intValue());
/*  982 */               if (itemTicket != null && plan != null && itemTicket.getPromoOptionSelected() == null) {
/*  983 */                 processItemPaymentPlans(itemTicket, plan);
/*  984 */                 validatePlan(context, ticket, plan, itemTicket);
/*      */               } 
/*      */             } 
/*      */           } 
/*      */           
/*  989 */           paymentPlanLiverpool.getPaymentPlanBenefits().add(plan);
/*  990 */           paymentPlanLiverpool.setBankName(bankName);
/*      */ 
/*      */           
/*  993 */           Iterator insIt = installmentsList.iterator();
/*  994 */           while (insIt.hasNext()) {
/*  995 */             String installment = insIt.next();
/*  996 */             if (!paymentPlanLiverpool.getInstallments().contains(installment)) {
/*  997 */               paymentPlanLiverpool.getInstallments().add(installment);
/*      */             }
/*      */           } 
/*      */           continue;
/*      */         } 
/* 1002 */         paymentPlanLiverpool = new PaymentPlanProcessedLiverpool();
/* 1003 */         paymentPlanLiverpool.setBankName(bankName);
/* 1004 */         paymentPlanLiverpool.setInstallments(installmentsList);
/* 1005 */         paymentPlanLiverpool.setBaseAmount(baseAmount);
/* 1006 */         paymentPlanLiverpool.setPlanName(planName);
/* 1007 */         paymentPlanLiverpool.setMinLimit(minLimit);
/* 1008 */         String descriptor = planName + " " + bankName;
/* 1009 */         paymentPlanLiverpool.setDescriptor(descriptor);
/*      */         
/* 1011 */         paymentPlanLiverpool.getPaymentPlanBenefits().add(plan);
/*      */ 
/*      */         
/* 1014 */         for (Iterator it = benefit.getAppliedLines().iterator(); it.hasNext(); ) {
/* 1015 */           IResponseLine apply = it.next();
/* 1016 */           Integer seq = new Integer(apply.getSequence());
/* 1017 */           paymentPlanLiverpool.getSequences().add(seq);
/* 1018 */           ItemTicketLiverpool itemTicket = (ItemTicketLiverpool)ticket.getItemTicket(seq.intValue());
/* 1019 */           if (itemTicket != null && plan != null && itemTicket.getPromoOptionSelected() == null) {
/* 1020 */             processItemPaymentPlans(itemTicket, plan);
/* 1021 */             validatePlan(context, ticket, plan, itemTicket);
/*      */           } 
/*      */         } 
/*      */         
/* 1025 */         plansMap.put(planBankKey, paymentPlanLiverpool);
/*      */       
/*      */       }
/* 1028 */       catch (PromoClientException e) {
/* 1029 */         throw BcBusinessExceptionFactory.create(51040);
/*      */       } 
/*      */     } 
/*      */ 
/*      */     
/* 1034 */     context.put("saveItemsPlans", Boolean.FALSE);
/* 1035 */     Collection plans = plansMap.values();
/* 1036 */     List paymentPlansProcessed = orderByGroup(plans);
/* 1037 */     return paymentPlansProcessed;
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   private List orderByGroup(Collection plans) {
/* 1047 */     List finalPaymentPlansList = new ArrayList();
/* 1048 */     List dilisaPaymentPlans = new ArrayList();
/* 1049 */     List externasPaymentPlans = new ArrayList();
/* 1050 */     List pagosFijosPaymentPlans = new ArrayList();
/* 1051 */     List otherPaymentPlans = new ArrayList();
/*      */     
/* 1053 */     Iterator plansIt = plans.iterator();
/* 1054 */     while (plansIt.hasNext()) {
/* 1055 */       PaymentPlanProcessedLiverpool pp = plansIt.next();
/* 1056 */       if (pp.getPlanName() != null && pp.getPlanName().indexOf("PAGOS FIJOS") > 0) {
/* 1057 */         pagosFijosPaymentPlans.add(pp); continue;
/* 1058 */       }  if (pp.getBankName().equals("DILISA")) {
/* 1059 */         dilisaPaymentPlans.add(pp); continue;
/* 1060 */       }  if (pp.getBankName().equals("EXTERNAS PARTICIPANTES")) {
/* 1061 */         externasPaymentPlans.add(pp); continue;
/*      */       } 
/* 1063 */       otherPaymentPlans.add(pp);
/*      */     } 
/*      */ 
/*      */     
/* 1067 */     finalPaymentPlansList.addAll(dilisaPaymentPlans);
/* 1068 */     finalPaymentPlansList.addAll(externasPaymentPlans);
/* 1069 */     finalPaymentPlansList.addAll(otherPaymentPlans);
/* 1070 */     finalPaymentPlansList.addAll(pagosFijosPaymentPlans);
/*      */     
/* 1072 */     return finalPaymentPlansList;
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   protected void evaluatePromoCoupon(List promoOptions, TicketLiverpool ticket) {
/* 1081 */     if (ticket != null && ticket.isGravty() && promoOptions != null && promoOptions.size() > 0) {
/* 1082 */       Iterator it = promoOptions.iterator();
/* 1083 */       while (it.hasNext()) {
/* 1084 */         IOption promoOption = it.next();
/* 1085 */         Iterator i = promoOption.getPromotions().iterator();
/* 1086 */         while (i.hasNext()) {
/* 1087 */           IPromotion promotion = i.next();
/* 1088 */           if (promotion.getConditionParticipants() != null && promotion.getConditionParticipants().size() > 0) {
/* 1089 */             Iterator itConPar = promotion.getConditionParticipants().iterator();
/* 1090 */             while (itConPar.hasNext()) {
/* 1091 */               IResponseLine line = itConPar.next();
/* 1092 */               String lineType = line.getLineType();
/*      */               
/* 1094 */               if (lineType.equalsIgnoreCase("coupon")) {
/* 1095 */                 int sequence = line.getSequence();
/* 1096 */                 List crmRenditionEnabledCoupons = ticket.getCrmRenditionCoupons();
/* 1097 */                 if (crmRenditionEnabledCoupons != null && crmRenditionEnabledCoupons.size() > 0) {
/* 1098 */                   for (Iterator it2 = crmRenditionEnabledCoupons.iterator(); it2.hasNext(); ) {
/* 1099 */                     CrmCouponDilisa crmCouponDilisa = it2.next();
/*      */                     
/* 1101 */                     Integer tipoPromo = ticket.getPromoOptionSelected();
/*      */ 
/*      */                     
/* 1104 */                     if (tipoPromo != null) {
/* 1105 */                       if (tipoPromo.intValue() == 0) {
/* 1106 */                         crmCouponDilisa.setConsumed(true); continue;
/* 1107 */                       }  if (tipoPromo.intValue() == 1) {
/* 1108 */                         crmCouponDilisa.setConsumed(false);
/*      */                       }
/*      */                     } 
/*      */                   } 
/*      */                 }
/*      */               } 
/*      */             } 
/*      */           } 
/*      */         } 
/*      */       } 
/*      */     } 
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   protected void evaluateParticipantsList(IPromotion promotion, TicketLiverpool ticket, Boolean tentative, Context context) {
/* 1128 */     List conditionParticipants = promotion.getConditionParticipants();
/* 1129 */     List benefits = promotion.getBenefits();
/* 1130 */     Iterator i = conditionParticipants.iterator();
/* 1131 */     while (i.hasNext()) {
/*      */       
/* 1133 */       IResponseLine line = i.next();
/* 1134 */       String lineType = line.getLineType();
/*      */       
/* 1136 */       if (lineType.equalsIgnoreCase("coupon")) {
/*      */ 
/*      */         
/* 1139 */         int sequence = line.getSequence();
/* 1140 */         List crmRenditionEnabledCoupons = ticket.getCrmRenditionCoupons();
/* 1141 */         if (crmRenditionEnabledCoupons != null && crmRenditionEnabledCoupons.size() > 0) {
/* 1142 */           for (Iterator it = crmRenditionEnabledCoupons.iterator(); it.hasNext(); ) {
/* 1143 */             CrmCouponDilisa crmCouponDilisa = it.next();
/* 1144 */             if (crmCouponDilisa.getPromoSequence() == sequence) {
/* 1145 */               crmCouponDilisa.setConsumed(true);
/*      */               
/*      */               break;
/*      */             } 
/*      */           } 
/*      */         }
/* 1151 */         if (tentative != null && tentative.booleanValue()) {
/*      */           try {
/* 1153 */             String id = (String)line.getAttributeValueByName("id");
/*      */             
/* 1155 */             List crmLoyaltyRenditionCoupons = ticket.getCrmLoyaltyRenditionCoupons();
/*      */             
/* 1157 */             if (crmLoyaltyRenditionCoupons != null && crmLoyaltyRenditionCoupons.size() > 0) {
/* 1158 */               for (Iterator it = crmLoyaltyRenditionCoupons.iterator(); it.hasNext(); ) {
/* 1159 */                 CrmCouponLoyalty crmLoyaltyCoupon = it.next();
/* 1160 */                 if (id.equalsIgnoreCase(crmLoyaltyCoupon.getProductNumber())) {
/* 1161 */                   crmLoyaltyCoupon.setTentative(tentative.booleanValue());
/*      */                   
/*      */                   break;
/*      */                 } 
/*      */               } 
/*      */             }
/* 1167 */             List crmSiebelRenditionCoupons = ticket.getCrmSiebelRenditionCoupons();
/*      */             
/* 1169 */             if (crmSiebelRenditionCoupons != null && crmSiebelRenditionCoupons.size() > 0) {
/* 1170 */               for (Iterator it = crmSiebelRenditionCoupons.iterator(); it.hasNext(); ) {
/* 1171 */                 CrmCouponSiebel crmSiebelCoupon = it.next();
/* 1172 */                 if (id.equalsIgnoreCase(crmSiebelCoupon.getIdOferta())) {
/* 1173 */                   crmSiebelCoupon.setTentative(tentative.booleanValue());
/*      */                   break;
/*      */                 } 
/*      */               } 
/*      */             }
/* 1178 */           } catch (PromoClientException e) {
/* 1179 */             logger.error("Error PromoClientException: " + e, (Throwable)e);
/*      */           } 
/*      */         }
/* 1182 */       } else if (lineType.equalsIgnoreCase("event") && (tentative == null || 
/* 1183 */         !tentative.booleanValue())) {
/*      */ 
/*      */         
/*      */         try {
/* 1187 */           String id = (String)line.getAttributeValueByName("id");
/* 1188 */           SuggestedParticipants suggestedParticipants = new SuggestedParticipants(id, benefits);
/* 1189 */           ticket.addSuggestedParticipantsEvents(suggestedParticipants);
/*      */         }
/* 1191 */         catch (PromoClientException e) {
/* 1192 */           logger.error("Error getAttributeValueByName id suggestedPromo:" + e, (Throwable)e);
/*      */         } 
/*      */       } 
/* 1195 */       clearFlagGravity(line, context);
/*      */     } 
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   protected void addLoyaltyBenefit(IBenefit benefit, Ticket ticket, IPromotion promotion) {
/* 1209 */     if (((TicketLiverpool)ticket).isEmployeeTransaction()) {
/*      */       return;
/*      */     }
/*      */     
/* 1213 */     Iterator j = benefit.getAppliedLines().iterator();
/* 1214 */     while (j.hasNext()) {
/* 1215 */       IResponseLine responseLine = j.next();
/* 1216 */       ItemTicketLiverpool itemTicketLiverpool = (ItemTicketLiverpool)ticket.getItemTicket(responseLine.getSequence());
/* 1217 */       if (itemTicketLiverpool != null && itemTicketLiverpool.getPromoOptionSelected() == null) {
/* 1218 */         itemTicketLiverpool.getLoyaltyBenefits().add(benefit);
/*      */       }
/*      */     } 
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   private void processItemPaymentPlans(ItemTicketLiverpool itemTicket, PaymentPlanBenefitDataLiverpool ppBenefitToEvaluate) {
/* 1231 */     if (itemTicket.isAnnulled() || itemTicket.getAnnulledBy() != null) {
/*      */       return;
/*      */     }
/*      */     
/* 1235 */     PaymentPlanBenefitDataLiverpool newPlan = new PaymentPlanBenefitDataLiverpool();
/*      */ 
/*      */ 
/*      */     
/*      */     try {
/* 1240 */       BeanUtils.copyProperties(newPlan, ppBenefitToEvaluate);
/* 1241 */     } catch (Exception e) {
/* 1242 */       logger.error(e.getMessage());
/*      */     } 
/*      */     
/* 1245 */     if (newPlan.getPlanId().intValue() != 0) {
/*      */       
/* 1247 */       String newPlanKey = newPlan.getPrinterMsg();
/*      */       
/* 1249 */       Map plansItMap = itemTicket.getPlansItMap();
/* 1250 */       PaymentPlanProcessedLiverpool paymentPlan = (PaymentPlanProcessedLiverpool)plansItMap.get(newPlanKey);
/*      */       
/* 1252 */       String[] newPlanInstallments = newPlan.getInstallments().split(",");
/* 1253 */       if (paymentPlan == null) {
/*      */         
/* 1255 */         if (isFinancingPlans(newPlan)) {
/* 1256 */           paymentPlan = updatePaymentPlan(newPlan, paymentPlan, ppBenefitToEvaluate);
/*      */         } else {
/* 1258 */           List installmentsList = new ArrayList();
/* 1259 */           for (int i = 0; i < newPlanInstallments.length; i++) {
/* 1260 */             String newInstallment = newPlanInstallments[i];
/* 1261 */             installmentsList.add(newInstallment);
/*      */           } 
/*      */           
/* 1264 */           paymentPlan = new PaymentPlanProcessedLiverpool();
/* 1265 */           paymentPlan.getPaymentPlanBenefits().add(newPlan);
/* 1266 */           paymentPlan.setInstallments(installmentsList);
/* 1267 */           paymentPlan.setBankName(ppBenefitToEvaluate.getBank());
/*      */         } 
/*      */         
/* 1270 */         plansItMap.put(newPlanKey, paymentPlan);
/*      */       } else {
/*      */         
/* 1273 */         Iterator plans = paymentPlan.getPaymentPlanBenefits().iterator();
/* 1274 */         while (plans.hasNext()) {
/* 1275 */           PaymentPlanBenefitDataLiverpool plan = plans.next();
/*      */ 
/*      */           
/* 1278 */           for (int i = 0; i < newPlanInstallments.length; i++) {
/* 1279 */             String newInstallment = newPlanInstallments[i];
/* 1280 */             if (!paymentPlan.getInstallments().contains(newInstallment)) {
/* 1281 */               String installments = plan.getInstallments() + "," + newPlan.getInstallments();
/* 1282 */               plan.setInstallments(installments);
/* 1283 */               paymentPlan.getInstallments().add(newInstallment);
/* 1284 */               paymentPlan.setBankName(ppBenefitToEvaluate.getBank());
/*      */             } 
/*      */           } 
/*      */         } 
/*      */       } 
/* 1289 */       itemTicket.setPlansItMap(plansItMap);
/*      */     } 
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   protected void addCouponMonetaryBenefit(IBenefit benefit, Ticket ticket, IPromotion promotion, Context context) {
/* 1302 */     Iterator j = benefit.getAppliedLines().iterator();
/* 1303 */     DecimalNumber totalCouponDiscount = DecimalNumber.ZERO;
/* 1304 */     while (j.hasNext()) {
/* 1305 */       IResponseLine responseLine = j.next();
/* 1306 */       ItemTicket itemTicket = ticket.getItemTicket(responseLine.getSequence());
/*      */       
/* 1308 */       if (itemTicket != null) {
/*      */         
/* 1310 */         setRedeemCouponBidirectionalAssociation(ticket, promotion, itemTicket);
/*      */         try {
/* 1312 */           String value = (String)responseLine.getAttributeValueByName("value");
/*      */           
/* 1314 */           DecimalNumber couponDiscount = new DecimalNumber(value);
/* 1315 */           if ((itemTicket.isReturned() && itemTicket.isVoiding()) || (!itemTicket.isReturned() && !itemTicket.isVoiding()))
/*      */           {
/* 1317 */             couponDiscount = couponDiscount.negate();
/*      */           }
/* 1319 */           itemTicket.setDiscountCouponsTotal(couponDiscount);
/* 1320 */           totalCouponDiscount = totalCouponDiscount.add(couponDiscount);
/* 1321 */         } catch (PromoClientException e) {
/* 1322 */           logger.error(e.getMessage(), (Throwable)e);
/*      */         } 
/*      */       } 
/*      */     } 
/* 1326 */     addMonetaryBenefit(benefit, ticket, promotion, context);
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   protected DecimalNumber calculateBaseAmountWithTaxes(Ticket ticket, IBenefit benefit) {
/* 1338 */     DecimalNumber baseAmountWithTaxes = DecimalNumber.ZERO;
/*      */     
/* 1340 */     Iterator appliedItems = benefit.getAppliedLines().iterator();
/*      */     
/* 1342 */     while (appliedItems.hasNext()) {
/*      */       
/* 1344 */       IResponseLine responseLine = appliedItems.next();
/*      */ 
/*      */ 
/*      */ 
/*      */       
/*      */       try {
/* 1350 */         ItemTicket itemTicket = ticket.getItemTicket(responseLine.getSequence());
/*      */         
/* 1352 */         if (itemTicket != null) {
/* 1353 */           DecimalNumber qty = new DecimalNumber((String)responseLine.getAttributeValueByName("qty"));
/* 1354 */           DecimalNumber xprice = new DecimalNumber((String)responseLine.getAttributeValueByName("xprice"));
/* 1355 */           DiscountCalculationData tcd = new DiscountCalculationData();
/* 1356 */           tcd = DiscountTaxesUtils.calculateDiscountTaxes(itemTicket, xprice, false);
/* 1357 */           DecimalNumber perceptions = itemTicket.getTotalPerceptions().div(itemTicket.getQuantity()).mul(qty).newScale();
/* 1358 */           baseAmountWithTaxes = baseAmountWithTaxes.add(tcd.grossAmount).add(perceptions);
/*      */         } 
/* 1360 */       } catch (Exception e) {
/* 1361 */         logger.error(e.getMessage(), e);
/*      */       } 
/*      */     } 
/* 1364 */     return baseAmountWithTaxes;
/*      */   }
/*      */ 
/*      */   
/*      */   private void validatePlan(Context context, TicketLiverpool ticket, PaymentPlanBenefitDataLiverpool plan, ItemTicketLiverpool itemTicket) {
/*      */     try {
/* 1370 */       if ((ticket != null && !ticket.getType().is(TransactionSubtype.SALE)) || !context.getBoolean("saveItemsPlans", Boolean.FALSE).booleanValue()) {
/*      */         return;
/*      */       }
/*      */       
/* 1374 */       if (!plan.getTlogMsg().equals("PAGOS FIJOS") && plan.getPlanId().intValue() > 0) {
/* 1375 */         List itemPlans = new ArrayList();
/* 1376 */         ItemOriginalPlans itemPlan = new ItemOriginalPlans();
/* 1377 */         itemPlan.setItem(itemTicket.getBarcode());
/* 1378 */         itemPlan.setInstallments(plan.getInstallments());
/* 1379 */         itemPlan.setPlanId(plan.getPlanId());
/* 1380 */         itemPlan.setTender(plan.getTender());
/* 1381 */         itemPlan.setTlogMessage(plan.getTlogMsg());
/* 1382 */         if (ticket.getItemOriginalPlans() == null) {
/* 1383 */           itemPlans.add(itemPlan);
/* 1384 */           ticket.setItemOriginalPlans(itemPlans);
/*      */         } else {
/* 1386 */           boolean encontrado = false;
/* 1387 */           ItemOriginalPlans itemOriginalPlan = null;
/* 1388 */           for (int i = 0; i < ticket.getItemOriginalPlans().size(); i++) {
/* 1389 */             itemOriginalPlan = ticket.getItemOriginalPlans().get(i);
/* 1390 */             if (itemPlan.getItem().equals(itemOriginalPlan.getItem()) && itemPlan
/* 1391 */               .getInstallments().equals(itemOriginalPlan.getInstallments()) && itemPlan
/* 1392 */               .getTlogMessage().equals(itemOriginalPlan.getTlogMessage()) && itemPlan
/* 1393 */               .getTender().equals(itemOriginalPlan.getTender())) {
/* 1394 */               encontrado = true;
/*      */               break;
/*      */             } 
/*      */           } 
/* 1398 */           if (!encontrado) {
/* 1399 */             itemPlans = ticket.getItemOriginalPlans();
/* 1400 */             itemPlans.add(itemPlan);
/* 1401 */             ticket.setItemOriginalPlans(itemPlans);
/*      */           } 
/*      */         } 
/*      */       } 
/* 1405 */     } catch (Exception e) {
/* 1406 */       logger.error("Error validatePlan:" + e.getMessage(), e);
/*      */     } 
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   protected boolean validateTentativeBenefits(IPromotion promotion) {
/* 1417 */     Iterator i = promotion.getBenefits().iterator();
/* 1418 */     while (i.hasNext()) {
/* 1419 */       IBenefit benefit = i.next();
/* 1420 */       if (benefit.getBenefitType().equals("TentativeBenefit")) {
/* 1421 */         return true;
/*      */       }
/*      */     } 
/* 1424 */     return false;
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   private void processBenefitsExtends(Ticket ticket, IBenefit benefit, StoreLiverpoolOptions so) throws PromoClientException {
/* 1436 */     TicketLiverpool ticketLiverpool = (TicketLiverpool)ticket;
/*      */ 
/*      */     
/* 1439 */     if (benefit.getBenefitType().equals("PaymentPlanBenefit") && benefit
/* 1440 */       .getAttributeValueByName("account") != null && benefit
/* 1441 */       .getAttributeValueByName("baseAmount") != null && benefit
/* 1442 */       .getAttributeValueByName("printerMessage") != null && benefit
/* 1443 */       .getAttributeValueByName("printerMessage").getValue().equals("LIVXTEND") && benefit
/* 1444 */       .getAttributeValueByName("displayMessage") != null && benefit
/* 1445 */       .getAttributeValueByName("displayMessage").getValue().equals("LIVXTEND")) {
/*      */       
/* 1447 */       String account = benefit.getAttributeValueByName("account").getValue();
/*      */       
/* 1449 */       DecimalNumber amount = DecimalNumber.ZERO;
/* 1450 */       ItemTicketLiverpool itemTicket = ticket.getNotAnnulledItems().get(0);
/* 1451 */       ItemLiverpool item = (ItemLiverpool)itemTicket.getItem();
/* 1452 */       DecimalNumber baseAmount = item.getPrice();
/* 1453 */       String porcentajeFinal = null;
/*      */       
/* 1455 */       List porcentXtend = so.getLiverpoolXtend();
/* 1456 */       if (porcentXtend == null || porcentXtend.isEmpty()) {
/* 1457 */         throw BcBusinessExceptionFactory.create(11718);
/*      */       }
/* 1459 */       Iterator it = porcentXtend.iterator();
/*      */       
/* 1461 */       while (it.hasNext()) {
/* 1462 */         ItemsExtend porcentajesxtend = it.next();
/* 1463 */         String[] skus = porcentajesxtend.getSku().split(",");
/*      */ 
/*      */         
/* 1466 */         for (int j = 0; j < skus.length; j++) {
/* 1467 */           String currentSku = skus[j].trim();
/*      */           
/* 1469 */           if (item.getInternalCode().equals(currentSku)) {
/*      */ 
/*      */             
/* 1472 */             porcentajeFinal = porcentajesxtend.getPorcentaje();
/*      */             break;
/*      */           } 
/*      */         } 
/*      */       } 
/* 1477 */       int installments = Integer.parseInt(benefit.getAttributeValueByName("installments").getValue());
/*      */       
/* 1479 */       if (porcentajeFinal != null) {
/* 1480 */         if (account.equals("ExtendP1")) {
/* 1481 */           amount = baseAmount.mul(new DecimalNumber(porcentajeFinal)).div(DecimalNumber.HUNDRED).newScale(2, 4);
/* 1482 */           itemTicket.setPrinterMsgExtends("$" + FormatUtilsLiverpool.formatDec(amount, null) + " a " + installments + " msi + $" + 
/* 1483 */               FormatUtilsLiverpool.formatDec(baseAmount.sub(amount), null) + " mes " + (installments + 1) + " pago final");
/* 1484 */           benefit.getAttributeValueByName("bank").setValue("Dilisa/LPC");
/* 1485 */           DecimalNumber Msi = (new DecimalNumber(amount)).div(new DecimalNumber(installments));
/* 1486 */           logger.debug("msi" + Msi);
/* 1487 */           ticketLiverpool.setInterestXtend(Msi.toString());
/*      */         }
/* 1489 */         else if (account.equals("ExtendP2")) {
/* 1490 */           amount = baseAmount.mul(new DecimalNumber(porcentajeFinal)).div(DecimalNumber.HUNDRED).newScale(2, 4);
/* 1491 */           amount = baseAmount.sub(amount);
/* 1492 */           benefit.getAttributeValueByName("planName").setValue("PAGO FINAL MES " + installments);
/* 1493 */           benefit.getAttributeValueByName("bank").setValue("-");
/*      */         } 
/*      */       } else {
/* 1496 */         throw BcBusinessExceptionFactory.create(11713);
/*      */       } 
/*      */       
/* 1499 */       benefit.getAttributeValueByName("baseAmount").setValue(amount.toString());
/*      */ 
/*      */       
/* 1502 */       ticket.getPromoPaymentPlans().add(benefit);
/*      */     } 
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   public void clearFlagGravity(IResponseLine line, Context context) {
/* 1510 */     TicketLiverpool ticketLiverpool = (TicketLiverpool)context.get("transaction");
/* 1511 */     StoreLiverpoolOptions slo = (StoreLiverpoolOptions)context.get("storeOptions");
/* 1512 */     boolean isConsumed = true;
/* 1513 */     if (slo != null && slo.isLoyaltyGRAVTY() && ticketLiverpool != null && ticketLiverpool.isGravty()) {
/* 1514 */       List crmRenditionEnabledCoupons = ticketLiverpool.getCrmRenditionCoupons();
/* 1515 */       if (crmRenditionEnabledCoupons != null && crmRenditionEnabledCoupons.size() > 0) {
/* 1516 */         for (Iterator it = crmRenditionEnabledCoupons.iterator(); it.hasNext(); ) {
/* 1517 */           CrmCouponDilisa crmCouponDilisa = it.next();
/* 1518 */           if (crmCouponDilisa != null && !crmCouponDilisa.isConsumed() && crmCouponDilisa.getCouponId() != null && crmCouponDilisa
/* 1519 */             .getCouponId().equals(ticketLiverpool.getCouponGravtyOffer())) {
/* 1520 */             isConsumed = false;
/*      */             break;
/*      */           } 
/*      */         } 
/*      */       }
/* 1525 */       if (ticketLiverpool.getItems() != null && ticketLiverpool.getItems().size() > 0 && !isConsumed) {
/* 1526 */         Iterator it = ticketLiverpool.getItems().iterator();
/* 1527 */         while (it.hasNext()) {
/* 1528 */           ItemTicketLiverpool itemTicketLiverpool = it.next();
/* 1529 */           if (itemTicketLiverpool.isColorLinesGravity()) {
/* 1530 */             itemTicketLiverpool.setColorLinesGravity(false);
/*      */           }
/*      */         } 
/*      */         
/* 1534 */         OperatorSession session = (OperatorSession)context.get("session");
/* 1535 */         session.getSerializedTransaction().setTransaction((Transaction)ticketLiverpool);
/*      */       } 
/*      */     } 
/*      */   }
/*      */ 
/*      */   
/*      */   private boolean isFinancingPlans(PaymentPlanBenefitDataLiverpool paymentPlan) {
/* 1542 */     if (paymentPlan == null) {
/* 1543 */       return false;
/*      */     }
/*      */     
/* 1546 */     return paymentPlan.getTlogMsg().equals("LEALTAD");
/*      */   }
/*      */   
/*      */   private boolean isFinancingPlans(String tlogMsg) {
/* 1550 */     if (tlogMsg == null) {
/* 1551 */       return false;
/*      */     }
/*      */     
/* 1554 */     return tlogMsg.equals("LEALTAD");
/*      */   }
/*      */ 
/*      */ 
/*      */   
/*      */   private PaymentPlanProcessedLiverpool updatePaymentPlan(PaymentPlanBenefitDataLiverpool newPlan, PaymentPlanProcessedLiverpool paymentPlan, PaymentPlanBenefitDataLiverpool ppBenefitToEvaluate) {
/* 1560 */     String[] newPlanInstallments = newPlan.getInstallments().split(",");
/*      */     
/* 1562 */     List installments = new ArrayList(Arrays.asList((Object[])newPlanInstallments));
/*      */     
/* 1564 */     paymentPlan = new PaymentPlanProcessedLiverpool();
/* 1565 */     paymentPlan.setInstallments(installments);
/* 1566 */     paymentPlan.setBankName(ppBenefitToEvaluate.getBank());
/* 1567 */     paymentPlan.setTlogMessage(newPlan.getTlogMsg());
/* 1568 */     paymentPlan.setFinancingPlan(Boolean.valueOf(isFinancingPlans(ppBenefitToEvaluate)));
/*      */     
/* 1570 */     newPlan.setFinancingPlan(Boolean.valueOf(isFinancingPlans(ppBenefitToEvaluate)));
/* 1571 */     paymentPlan.getPaymentPlanBenefits().add(newPlan);
/* 1572 */     return paymentPlan;
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   private void addBenefitTradeIn(TicketLiverpool ticket) {
/* 1584 */     Iterator i = ticket.getItemsWithoutAnnulled().iterator();
/* 1585 */     while (i.hasNext()) {
/* 1586 */       ItemTicketLiverpool itemTicketLiverpool = i.next();
/* 1587 */       ItemLiverpool itemLiverpool = (ItemLiverpool)itemTicketLiverpool.getItem();
/*      */       
/* 1589 */       if (itemLiverpool != null && itemLiverpool
/* 1590 */         .isSkuCommodity() && ticket
/* 1591 */         .getTradeIn() != null) {
/*      */ 
/*      */         
/* 1594 */         DecimalNumber promoDiscount = ticket.getTradeIn().getAmount().negate();
/*      */         
/* 1596 */         DecimalNumber totalPromo = (ticket.getPromoDiscountTotal() != null) ? ticket.getPromoDiscountTotal() : DecimalNumber.ZERO;
/*      */ 
/*      */         
/* 1599 */         DecimalNumber promoDiscountableTotal = (ticket.getPromoDiscountTotal() != null) ? ticket.getPromoDiscountableTotal() : DecimalNumber.ZERO;
/*      */         
/* 1601 */         itemTicketLiverpool.setDiscountPromoTotal(itemTicketLiverpool.getDiscountPromoTotal().add(promoDiscount));
/*      */         
/* 1603 */         totalPromo = totalPromo.add(promoDiscount);
/* 1604 */         if (!itemTicketLiverpool.getItem().getDiscountsNotAllowed().booleanValue()) {
/* 1605 */           promoDiscountableTotal = promoDiscountableTotal.add(promoDiscount);
/*      */         }
/*      */         
/* 1608 */         if (itemTicketLiverpool.getPromocionesTemporales() == null) {
/* 1609 */           itemTicketLiverpool.setPromocionesTemporales(new ArrayList());
/*      */         }
/* 1611 */         ItemBenefitLiverpool itemBenefitLiverpool = new ItemBenefitLiverpool();
/* 1612 */         itemBenefitLiverpool.setPrinterMessage(Messages.get("label.promo.printer.message"));
/* 1613 */         itemBenefitLiverpool.setValue(ticket.getTradeIn().getAmount());
/* 1614 */         itemBenefitLiverpool.setTlogMessage("");
/* 1615 */         itemTicketLiverpool.getPromocionesTemporales().add(itemBenefitLiverpool);
/*      */         
/* 1617 */         ticket.setPromoDiscountTotal(totalPromo.isNegative() ? totalPromo : totalPromo.negate());
/* 1618 */         ticket.setPromoDiscountableTotal(promoDiscountableTotal);
/*      */         break;
/*      */       } 
/*      */     } 
/*      */   }
/*      */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\promo\ApplyBenefitsLiverpoolRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */