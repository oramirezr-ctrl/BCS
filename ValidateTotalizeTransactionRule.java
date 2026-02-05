/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules;
/*     */ 
/*     */ import ar.com.retailsolutions.promo.client.IContext;
/*     */ import ar.com.retailsolutions.promo.client.IRequestLine;
/*     */ import ar.com.retailsolutions.promo.client.util.PromoClientException;
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcAdditionalDataRequiredException;
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.core.exceptions.BcException;
/*     */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*     */ import com.synthesis.bridge.bcore.daos.ITerminalDAO;
/*     */ import com.synthesis.bridge.bcore.entities.requests.FieldRequest;
/*     */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.Transaction;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.ConstantsLiverpoolModel;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemTicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.configuration.TerminalConfigurationLvpl;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.items.OptionGroupSelected;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.requests.FieldLiverpoolRequest;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.retailModel.TerminalLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.PromoUtilLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.util.ArrayList;
/*     */ import java.util.Iterator;
/*     */ import java.util.List;
/*     */ import java.util.Map;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ import org.apache.log4j.Logger;
/*     */ 
/*     */ 
/*     */ public class ValidateTotalizeTransactionRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*  42 */   private static final Logger logger = Logger.getLogger(ValidateTotalizeTransactionRule.class);
/*     */   
/*     */   protected String doIt(Context context) {
/*  45 */     (new ContextAssertions(context)).mandatory("session", OperatorSession.class)
/*  46 */       .optional("itemsOptionSelected", List.class);
/*     */     
/*  48 */     OperatorSession session = (OperatorSession)context.get("session");
/*     */ 
/*     */     
/*  51 */     Object trx = session.getSerializedTransaction().getTransaction();
/*     */     
/*  53 */     if (!(trx instanceof TicketLiverpool)) {
/*  54 */       logger.warn("[ValidateTotalizeTransactionRule] Transacción no es TicketLiverpool. Tipo recibido: " + ((trx != null) ? trx
/*  55 */           .getClass().getName() : "null"));
/*  56 */       return null;
/*     */     } 
/*     */     
/*  59 */     TicketLiverpool ticket = (TicketLiverpool)trx;
/*     */     
/*  61 */     if (ticket == null) {
/*  62 */       logger.warn("[ValidateTotalizeTransactionRule] ticket es null luego del cast");
/*  63 */       return null;
/*     */     } 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/*  69 */     if (ticket.is(TransactionSubtypeLiverpool.REFUND_NORMAL) || ticket
/*  70 */       .is(TransactionSubtypeLiverpool.REFUND_CENTRO_DISENO_INTERIORES) || ticket
/*  71 */       .is(TransactionSubtypeLiverpool.REFUND_GIFTS_PLAN) || ticket
/*  72 */       .is(TransactionSubtypeLiverpool.REFUND_SASTRERIA)) {
/*  73 */       if (ticket.getRefundCause() != null)
/*     */       {
/*     */         
/*  76 */         if (ConstantsLiverpoolModel.RefundCause.CAMBIO_IGUAL_PRECIO.equals(ticket.getRefundCause()) && 
/*  77 */           ticket.getNotAnnulledItems().size() != 2) {
/*  78 */           throw BcBusinessExceptionFactory.create(51033);
/*     */         }
/*     */       }
/*     */ 
/*     */       
/*  83 */       if (ticket.isAssurances()) {
/*  84 */         ticket.setPoliza(validateAssurancePolicy(session, context));
/*     */       }
/*     */     } 
/*     */ 
/*     */     
/*  89 */     if ((ticket.is(TransactionSubtypeLiverpool.PAYMENT_SEGMENT_CARD) || ticket
/*  90 */       .is(TransactionSubtypeLiverpool.PROMASS_PAYMENT_SEGMENT_CARD)) && 
/*  91 */       ticket.getAccountPayment() != null && (
/*  92 */       ticket.getAccountPayment().getSegments() == null || ticket
/*  93 */       .getAccountPayment().getSegments().isEmpty())) {
/*  94 */       throw BcBusinessExceptionFactory.create(11158);
/*     */     }
/*     */ 
/*     */ 
/*     */     
/*  99 */     if (!ticket.is(TransactionSubtypeLiverpool.PAYMENT_TOTAL_CARD) && 
/* 100 */       !ticket.is(TransactionSubtypeLiverpool.PAYMENT_SEGMENT_CARD) && 
/* 101 */       !ticket.is(TransactionSubtypeLiverpool.SERVICES_PAYMENT_AND_EXTERNAL_CARDS) && 
/* 102 */       !ticket.is(TransactionSubtypeLiverpool.SALE_MONEDERO) && 
/* 103 */       !ticket.is(TransactionSubtypeLiverpool.SALE_MONEDERO_PROMASS) && 
/* 104 */       !ticket.is(TransactionSubtypeLiverpool.PROMASS_PAYMENT_SEGMENT_CARD) && 
/* 105 */       !ticket.is(TransactionSubtypeLiverpool.PROMASS_PAYMENT_TOTAL_CARD) && 
/* 106 */       !ticket.is(TransactionSubtype.PAYMENT_ON_ACCOUNT) && 
/* 107 */       !ticket.is(TransactionSubtypeLiverpool.RETURN_LIVERPOOL_XTEND)) {
/*     */ 
/*     */       
/* 110 */       if (ticket.getActiveItems().size() == 0) {
/* 111 */         throw BcBusinessExceptionFactory.create(11275);
/*     */       }
/*     */ 
/*     */       
/* 115 */       boolean isSelectedPromo = (context.get("itemsOptionSelected") != null || context.get("promoOptionSelected") != null);
/*     */       
/* 117 */       if (!ticket.getType().is(TransactionSubtypeLiverpool.CANCEL_TRANSACTION) && !isSelectedPromo && ticket != null && ticket.getTotal().equals(DecimalNumber.ZERO) && (ticket
/* 118 */         .getRefundCause() == null || !ticket.getRefundCause().equals(ConstantsLiverpoolModel.RefundCause.CAMBIO_IGUAL_PRECIO)) && (ticket
/* 119 */         .getService() == null || !ticket.getService().isAgencyBSP()) && 
/* 120 */         !ticket.isGiftWithSell()) {
/* 121 */         throw BcBusinessExceptionFactory.create(11385);
/*     */       }
/*     */ 
/*     */       
/* 125 */       if (ticket.is(TransactionSubtypeLiverpool.SALE_LIVERPOOL_TRADE_IN) && context
/* 126 */         .get("promoOptionSelected") == null) {
/*     */ 
/*     */ 
/*     */         
/* 130 */         Iterator i = ticket.getItemsWithoutAnnulled().iterator();
/* 131 */         while (i.hasNext()) {
/* 132 */           ItemTicketLiverpool itemTicketLiverpool = i.next();
/* 133 */           ItemLiverpool itemLiverpool = (ItemLiverpool)itemTicketLiverpool.getItem();
/*     */           
/* 135 */           if (itemLiverpool != null && itemLiverpool
/* 136 */             .isSkuCommodity() && itemTicketLiverpool
/* 137 */             .getExtendedPrice().add(itemTicketLiverpool.getDiscountPromoTotal()).isNegative()) {
/* 138 */             throw BcBusinessExceptionFactory.create(11694);
/*     */           }
/*     */         } 
/*     */       } 
/*     */     } 
/*     */ 
/*     */     
/*     */     try {
/* 146 */       String terminalCode = (String)context.get("terminalCode");
/*     */       
/* 148 */       TerminalLiverpool terminal = (TerminalLiverpool)context.get("terminal");
/*     */       
/* 150 */       if (terminalCode != null && 
/* 151 */         terminal == null) {
/* 152 */         ITerminalDAO terminalDao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/* 153 */         terminal = (TerminalLiverpool)terminalDao.findByTerminalCode(terminalCode);
/*     */       } 
/*     */ 
/*     */       
/* 157 */       StoreLiverpoolOptions so = (StoreLiverpoolOptions)context.get("storeOptions");
/*     */       
/* 159 */       TerminalConfigurationLvpl terminalconf = Util.getTerminalConfigurationLvpl(so.getTerminalsConfigurations(), terminal
/* 160 */           .getNvram().getTerminalType());
/*     */       
/* 162 */       if (terminalconf != null && !terminalconf.isPromoByTransaction() && terminalconf.isEvaluateOptionGroup()) {
/* 163 */         validateOptionsSelected(ticket, context);
/*     */       }
/*     */     }
/* 166 */     catch (PromoClientException e) {
/* 167 */       logger.error(e, (Throwable)e);
/*     */     } 
/*     */     
/* 170 */     context.put("transaction", ticket);
/*     */     
/* 172 */     return null;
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
/*     */   private void validateOptionsSelected(TicketLiverpool ticket, Context context) throws PromoClientException {
/* 184 */     if (context.get("itemsOptionSelected") != null) {
/* 185 */       List optionsGroupsSelectedCtx = (List)context.get("itemsOptionSelected");
/*     */ 
/*     */       
/* 188 */       if (optionsGroupsSelectedCtx != null && optionsGroupsSelectedCtx.size() > 0) {
/* 189 */         OperatorSession session = (OperatorSession)context.get("session");
/*     */         
/* 191 */         IContext promoContext = session.getPromoContext();
/*     */ 
/*     */         
/* 194 */         for (int i = 0; i < optionsGroupsSelectedCtx.size(); i++) {
/* 195 */           List mapsList = optionsGroupsSelectedCtx.get(i);
/*     */           
/* 197 */           List optionsGroupsSelected = new ArrayList();
/*     */           
/* 199 */           Map optionsGroupsMap = mapsList.get(0);
/*     */ 
/*     */ 
/*     */           
/* 203 */           String itemSequence = optionsGroupsMap.get("sequence").toString();
/*     */           
/* 205 */           if (StringUtils.isNumeric(itemSequence) && StringUtils.isNotEmpty(itemSequence)) {
/*     */ 
/*     */ 
/*     */             
/* 209 */             ItemTicketLiverpool itemLvpl = (ItemTicketLiverpool)ticket.getItemTicketForSecuence(Integer.valueOf(itemSequence).intValue());
/*     */             
/* 211 */             if (itemLvpl != null) {
/*     */ 
/*     */ 
/*     */ 
/*     */               
/* 216 */               List optsGroupsSelectedCtx = (List)optionsGroupsMap.get("optionsGroupsSelected");
/*     */               
/* 218 */               if (optionsGroupsSelectedCtx != null && optionsGroupsSelectedCtx.size() > 0) {
/* 219 */                 for (int j = 0; j < optsGroupsSelectedCtx.size(); j++) {
/* 220 */                   List optionsList = optsGroupsSelectedCtx.get(j);
/* 221 */                   String optStr = optionsList.get(0).toString();
/*     */                   
/* 223 */                   Map options = Util.getMapToString(optStr);
/* 224 */                   String id = options.get("id").toString();
/* 225 */                   String option = options.get("option").toString();
/*     */                   
/* 227 */                   OptionGroupSelected optSelected = new OptionGroupSelected();
/* 228 */                   optSelected.setId(Integer.valueOf(id).intValue());
/* 229 */                   optSelected.setOption(Integer.valueOf(option).intValue());
/* 230 */                   optionsGroupsSelected.add(optSelected);
/* 231 */                   if (promoContext != null) {
/* 232 */                     IRequestLine line = PromoUtilLiverpool.populatePromoItemChange(promoContext, id, option);
/*     */                     
/* 234 */                     promoContext.addLine(line, new Integer(itemLvpl.getPromoSequence()));
/*     */                   } 
/*     */                 } 
/*     */               }
/*     */               
/* 239 */               itemLvpl.setOptionsGroupsSelected(optionsGroupsSelected);
/*     */             } 
/*     */           } 
/*     */         } 
/*     */       } 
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
/*     */   private String validateAssurancePolicy(OperatorSession session, Context context) {
/*     */     try {
/* 256 */       (new ContextAssertions(context)).mandatory("assurancesPolicyNumber", String.class);
/* 257 */     } catch (Exception e) {
/* 258 */       if (session.getSerializedTransaction() != null && session
/* 259 */         .getSerializedTransaction().getTransaction() != null && session
/* 260 */         .getSerializedTransaction().getTransaction() instanceof TicketLiverpool) {
/* 261 */         TicketLiverpool ticketLiverpool = (TicketLiverpool)session.getSerializedTransaction().getTransaction();
/* 262 */         if (ticketLiverpool.getCdpRefundSaleType() != null) {
/* 263 */           context.put("cdpRefundSaleType", ticketLiverpool.getCdpRefundSaleType());
/* 264 */           ticketLiverpool.setCdpRefundSaleType(null);
/* 265 */           session.getSerializedTransaction().setTransaction((Transaction)ticketLiverpool);
/*     */         } 
/*     */       } 
/* 268 */       FieldLiverpoolRequest _fieldRequest = new FieldLiverpoolRequest("assurancesPolicyNumber", "alphanumeric", "", "labelTitlePolicyNumber");
/*     */ 
/*     */       
/* 271 */       Util.getFieldRequestSaleType(_fieldRequest, context, null, null);
/* 272 */       session.addFieldRequest((FieldRequest)_fieldRequest);
/* 273 */       throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*     */     } 
/*     */     
/* 276 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/* 277 */     String _policyNumber = (String)context.get("assurancesPolicyNumber");
/*     */     
/* 279 */     if (!StringUtils.isNumeric(_policyNumber)) {
/* 280 */       throw BcBusinessExceptionFactory.create(11332, new String[] { storeOptions
/* 281 */             .getMinAssuranceDigits().intValue() + "", storeOptions
/* 282 */             .getMaxAssuranceDigits().intValue() + "" });
/*     */     }
/*     */     
/* 285 */     if (_policyNumber.length() < storeOptions.getMinAssuranceDigits().intValue() || _policyNumber
/* 286 */       .length() > storeOptions.getMaxAssuranceDigits().intValue()) {
/* 287 */       BcException exception = BcBusinessExceptionFactory.create(11332, (Object[])new String[] { storeOptions
/* 288 */             .getMinAssuranceDigits().intValue() + "", storeOptions
/* 289 */             .getMaxAssuranceDigits().intValue() + "" });
/* 290 */       exception.setContextString("assurancesPolicyNumber");
/* 291 */       throw exception;
/*     */     } 
/* 293 */     return _policyNumber;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\ValidateTotalizeTransactionRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */