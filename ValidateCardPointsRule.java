/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcAdditionalDataRequiredException;
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.representations.EntryMethodData;
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*     */ import com.synthesis.bridge.bcore.daos.ITerminalDAO;
/*     */ import com.synthesis.bridge.bcore.entities.requests.FieldRequest;
/*     */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.ConstantsLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.exception.BcAdditionalDataChoiceException;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.LiverpoolCardPrefix;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.PuntosBancomerDTO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.PuntosMasterCardDTO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.requests.FieldLiverpoolRequest;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.util.ArrayList;
/*     */ import java.util.List;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ValidateCardPointsRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*     */   protected String doIt(Context context) {
/*  36 */     (new ContextAssertions(context))
/*  37 */       .optional("cardPaymentResponseDto", InputMessageLiverpoolDTO.class)
/*  38 */       .optional("cardPrefix", LiverpoolCardPrefix.class)
/*  39 */       .optional("transaction", TicketLiverpool.class);
/*     */     
/*  41 */     LiverpoolCardPrefix prefix = (LiverpoolCardPrefix)context.get("cardPrefix");
/*  42 */     TicketLiverpool ticketLiverpool = (TicketLiverpool)context.get("transaction");
/*     */     
/*  44 */     InputMessageLiverpoolDTO inputDto = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/*     */     
/*  46 */     EntryMethodData inputType = (EntryMethodData)context.get("entryMethod");
/*     */ 
/*     */ 
/*     */     
/*  50 */     if (inputType != null && !EntryMethodData.PPAD.is(inputType)) {
/*  51 */       return null;
/*     */     }
/*  53 */     boolean isTrxSaleSelfcheckout = Util.isTrxSaleSelfCheckOut(context, ticketLiverpool, (ITerminalDAO)DaoFactory.create(ITerminalDAO.class));
/*  54 */     validatePuntosBancomer(context, ticketLiverpool, prefix, inputDto, isTrxSaleSelfcheckout);
/*  55 */     validatePuntosMasterCard(context, ticketLiverpool, prefix, inputDto);
/*     */     
/*  57 */     return null;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private void validatePuntosMasterCard(Context context, TicketLiverpool ticketLiverpool, LiverpoolCardPrefix prefix, InputMessageLiverpoolDTO inputDto) {
/*  64 */     if (context.getBool("puntosBancomerAccepted", false)) {
/*     */       return;
/*     */     }
/*     */     
/*  68 */     InputMessageLiverpoolDTO messageLiverpoolDTO = null;
/*  69 */     if (context.get("cardPaymentResponseDto") != null) {
/*  70 */       messageLiverpoolDTO = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/*     */     }
/*     */ 
/*     */     
/*  74 */     boolean puntosMasterCardAccepted = context.getBool("puntosMasterCardAccepted", false);
/*     */ 
/*     */     
/*  77 */     if (messageLiverpoolDTO != null && messageLiverpoolDTO.isAutografa() && puntosMasterCardAccepted) {
/*  78 */       throw BcBusinessExceptionFactory.create(11071);
/*     */     }
/*     */ 
/*     */     
/*  82 */     if (puntosMasterCardAccepted && (prefix == null || !prefix.getPuntosMasterCard().booleanValue())) {
/*  83 */       throw BcBusinessExceptionFactory.create(51437);
/*     */     }
/*     */     
/*  86 */     if (!context.getBool("consulting", false) && 
/*  87 */       !context.getBool("consultingPuntosBancomer", false) && ticketLiverpool != null && 
/*  88 */       !ticketLiverpool.getType().is(TransactionSubtypeLiverpool.CANCEL_TRANSACTION) && 
/*  89 */       !ticketLiverpool.getType().is(TransactionSubtypeLiverpool.RETURN) && 
/*  90 */       !ticketLiverpool.getAdditionalSubType().is(TransactionSubtypeLiverpool.DISPOSICION_EFECTIVO))
/*     */     {
/*     */       
/*  93 */       if (prefix != null && prefix.getPuntosMasterCard() != null && prefix.getPuntosMasterCard().booleanValue()) {
/*     */         
/*  95 */         context.put("isPuntosMasterCard", Boolean.TRUE);
/*     */ 
/*     */         
/*     */         try {
/*  99 */           (new ContextAssertions(context)).mandatory("puntosMasterCardAccepted", Boolean.class);
/*     */         }
/* 101 */         catch (Exception e) {
/* 102 */           throw new BcAdditionalDataChoiceException(new FieldRequest("puntosMasterCardAccepted", "dataType"), ConstantsLiverpool.ChoiceType.CHOICE_BUTTON);
/*     */         } 
/*     */ 
/*     */ 
/*     */         
/* 107 */         if (puntosMasterCardAccepted) {
/* 108 */           boolean searchPuntosMasterCard = context.getBool("searchPuntosMasterCard", false);
/*     */ 
/*     */           
/* 111 */           if (searchPuntosMasterCard) {
/* 112 */             searchPuntosMasterCard = false;
/*     */           } else {
/* 114 */             validatePrinter(context);
/* 115 */             searchPuntosMasterCard = true;
/*     */           } 
/*     */           
/* 118 */           if (!searchPuntosMasterCard) {
/* 119 */             PuntosMasterCardDTO puntosMasterCardDTO = (PuntosMasterCardDTO)context.get("puntosMasterCardDto");
/* 120 */             if (inputDto != null && inputDto.getAccount() != null && puntosMasterCardDTO != null && puntosMasterCardDTO
/* 121 */               .getAccount() != null && 
/* 122 */               !inputDto.getAccount().equals(puntosMasterCardDTO.getAccount())) {
/* 123 */               String firstAccount = StringUtils.right(puntosMasterCardDTO.getAccount(), 4);
/* 124 */               throw BcBusinessExceptionFactory.create(11428, new Object[] { firstAccount });
/*     */             } 
/*     */           } 
/*     */ 
/*     */           
/* 129 */           context.put("searchPuntosMasterCard", new Boolean(searchPuntosMasterCard));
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
/*     */   
/*     */   private void validatePuntosBancomer(Context context, TicketLiverpool ticketLiverpool, LiverpoolCardPrefix prefix, InputMessageLiverpoolDTO inputDto, boolean isTrxSaleSelfcheckout) {
/* 144 */     if (context.getBool("puntosMasterCardAccepted", false)) {
/*     */       return;
/*     */     }
/*     */ 
/*     */     
/* 149 */     boolean puntosBmerAccepted = context.getBool("puntosBancomerAccepted", false);
/* 150 */     if (puntosBmerAccepted && (prefix == null || !prefix.getPuntosBancomer().booleanValue())) {
/* 151 */       throw BcBusinessExceptionFactory.create(51199);
/*     */     }
/*     */     
/* 154 */     if (!context.getBool("consulting", false) && 
/* 155 */       !context.getBool("consultingPuntosBancomer", false) && ticketLiverpool != null && 
/* 156 */       !ticketLiverpool.getType().is(TransactionSubtypeLiverpool.CANCEL_TRANSACTION) && 
/* 157 */       !ticketLiverpool.getType().is(TransactionSubtypeLiverpool.RETURN) && 
/* 158 */       !ticketLiverpool.getAdditionalSubType().is(TransactionSubtypeLiverpool.DISPOSICION_EFECTIVO)) {
/*     */ 
/*     */       
/* 161 */       if (prefix != null && prefix.getPuntosBancomer() != null && prefix.getPuntosBancomer().booleanValue()) {
/*     */         
/* 163 */         context.put("isPuntosBancomerCard", Boolean.TRUE);
/*     */ 
/*     */         
/* 166 */         if (context.get("useBBVAPoints") != null && context
/* 167 */           .get("puntosBancomerAccepted") == null) {
/* 168 */           puntosBmerAccepted = true;
/* 169 */           context.put("puntosBancomerAccepted", Boolean.TRUE);
/*     */         } 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */         
/*     */         try {
/* 177 */           (new ContextAssertions(context)).mandatory("puntosBancomerAccepted", Boolean.class);
/*     */         }
/* 179 */         catch (Exception e) {
/* 180 */           FieldLiverpoolRequest fieldRequest = new FieldLiverpoolRequest("puntosBancomerAccepted", "dataType");
/*     */           
/* 182 */           fieldRequest.putAdditionalInformation("isTrxSelfCheckout", new Boolean(isTrxSaleSelfcheckout));
/*     */           
/* 184 */           throw new BcAdditionalDataChoiceException(fieldRequest, ConstantsLiverpool.ChoiceType.CHOICE_BUTTON);
/*     */         } 
/*     */ 
/*     */ 
/*     */         
/* 189 */         if (puntosBmerAccepted) {
/*     */           
/* 191 */           boolean searchPuntosBancomer = context.getBool("searchPuntosBancomer", false);
/*     */ 
/*     */           
/* 194 */           if (searchPuntosBancomer) {
/*     */             
/* 196 */             searchPuntosBancomer = false;
/*     */           } else {
/*     */             
/* 199 */             validatePrinter(context);
/*     */ 
/*     */             
/* 202 */             searchPuntosBancomer = true;
/*     */           } 
/*     */ 
/*     */ 
/*     */           
/* 207 */           if (!searchPuntosBancomer) {
/*     */             
/* 209 */             PuntosBancomerDTO puntosBancomerDTO = (PuntosBancomerDTO)context.get("puntosBancomerDto");
/* 210 */             if (inputDto != null && inputDto.getAccount() != null && puntosBancomerDTO != null && puntosBancomerDTO
/* 211 */               .getAccount() != null && 
/* 212 */               !inputDto.getAccount().equals(puntosBancomerDTO.getAccount())) {
/* 213 */               String firstAccount = StringUtils.right(puntosBancomerDTO.getAccount(), 4);
/* 214 */               throw BcBusinessExceptionFactory.create(11273, new Object[] { firstAccount });
/*     */             } 
/*     */           } 
/*     */ 
/*     */           
/* 219 */           context.put("searchPuntosBancomer", new Boolean(searchPuntosBancomer));
/*     */         } 
/*     */       } 
/* 222 */     } else if (context.getBool("consultingPuntosBancomer", false)) {
/*     */       
/* 224 */       if (prefix != null && prefix.getPuntosBancomer() != null && prefix.getPuntosBancomer().booleanValue()) {
/* 225 */         context.put("isPuntosBancomerCard", Boolean.TRUE);
/*     */       } else {
/* 227 */         throw BcBusinessExceptionFactory.create(11182);
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   private void validatePrinter(Context context) {
/* 234 */     OperatorSession session = (OperatorSession)context.get("session");
/*     */     
/*     */     try {
/* 237 */       (new ContextAssertions(context)).mandatory("printerStationType", Integer.class);
/* 238 */     } catch (Exception e) {
/* 239 */       if (session != null) {
/* 240 */         session.addFieldRequest(new FieldRequest("printerStationType", "integer"));
/*     */         
/* 242 */         throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*     */       } 
/* 244 */       List fieldRequests = new ArrayList();
/* 245 */       fieldRequests.add(new FieldRequest("printerStationType", "integer"));
/*     */       
/* 247 */       throw new BcAdditionalDataRequiredException(fieldRequests);
/*     */     } 
/*     */ 
/*     */     
/*     */     try {
/* 252 */       (new ContextAssertions(context)).mandatory("printerTypeName", String.class);
/* 253 */     } catch (Exception e) {
/* 254 */       if (session != null) {
/* 255 */         session.addFieldRequest(new FieldRequest("printerTypeName", "alphanumeric"));
/*     */         
/* 257 */         throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*     */       } 
/* 259 */       List fieldRequests = new ArrayList();
/* 260 */       fieldRequests.add(new FieldRequest("printerTypeName", "alphanumeric"));
/*     */       
/* 262 */       throw new BcAdditionalDataRequiredException(fieldRequests);
/*     */     } 
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\ValidateCardPointsRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */