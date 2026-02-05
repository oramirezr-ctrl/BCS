/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments.card;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcAdditionalDataRequiredException;
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.representations.EntryMethodData;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.business.rules.transactions.GetCardPrefixRule;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*     */ import com.synthesis.bridge.bcore.daos.ITerminalDAO;
/*     */ import com.synthesis.bridge.bcore.entities.StoreOptions;
/*     */ import com.synthesis.bridge.bcore.entities.requests.FieldRequest;
/*     */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.util.ExceptionUtils;
/*     */ import com.synthesis.bridge.liverpool.bcore.daos.ICardPrefixDAO;
/*     */ import com.synthesis.bridge.liverpool.bcore.daos.ICardPrefixSuburbiaDAO;
/*     */ import com.synthesis.bridge.liverpool.bcore.daos.gsa.impl.files.CardPrefixSuburbiaDAO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.BankLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.BankSuburbia;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.LiverpoolCardPrefix;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.PaymentTransactionLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.requests.FieldLiverpoolRequest;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.helper.eic.helper.ConfiguratorHelperGSA;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import com.synthesis.bridge.liverpool.bcore.xml.config.BC3Configuration;
/*     */ import com.synthesis.bridge.liverpool.bcore.xml.helper.XMLBC3Configurator;
/*     */ import java.util.ArrayList;
/*     */ import java.util.Arrays;
/*     */ import java.util.Iterator;
/*     */ import java.util.List;
/*     */ import org.apache.log4j.Logger;
/*     */ 
/*     */ public class GetCardPrefixLiverpoolRule
/*     */   extends GetCardPrefixRule
/*     */ {
/*  41 */   public static final Logger logger = Logger.getLogger(CardPrefixSuburbiaDAO.class);
/*     */ 
/*     */   
/*     */   public String doIt(Context context) {
/*  45 */     (new ContextAssertions(context))
/*  46 */       .optional("cardPaymentResponseDto", InputMessageLiverpoolDTO.class)
/*  47 */       .mandatory("storeOptions", StoreOptions.class)
/*  48 */       .optional("consulting", Boolean.class)
/*  49 */       .optional("transaction", TicketLiverpool.class)
/*  50 */       .optional("account", String.class)
/*  51 */       .optional("session", OperatorSession.class);
/*     */ 
/*     */     
/*  54 */     InputMessageLiverpoolDTO inputDto = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/*  55 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*  56 */     String cardAccount = context.getString("account");
/*     */     
/*  58 */     ICardPrefixDAO cardPrefixDao = (ICardPrefixDAO)DaoFactory.create(ICardPrefixDAO.class);
/*     */     
/*  60 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*  61 */     OperatorSession session = (OperatorSession)context.get("session");
/*     */     
/*  63 */     if (inputDto != null && inputDto.getAccount() != null) {
/*     */       
/*  65 */       if (inputDto.getAccount().length() >= 6) {
/*  66 */         LiverpoolCardPrefix prefix = null;
/*  67 */         ITerminalDAO terminalDao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/*     */         
/*  69 */         if (Util.isSuburbiaTerminal(context, terminalDao) && (Util.isKioskoTerminal(context, terminalDao) || Util.isTCPIPTerminal(context, terminalDao))) {
/*  70 */           String account = inputDto.getAccount();
/*  71 */           ICardPrefixSuburbiaDAO cardPrefixDaoSub = (ICardPrefixSuburbiaDAO)DaoFactory.create(ICardPrefixSuburbiaDAO.class);
/*  72 */           prefix = cardPrefixDaoSub.findByPrefixLiverpool(context, account, storeOptions.getCardTender());
/*  73 */           if (prefix == null) {
/*  74 */             EntryMethodData inputType = (EntryMethodData)context.get("entryMethod");
/*     */             
/*  76 */             if (account.length() == 16 && inputType != null && inputType.is(EntryMethodData.PPAD)) {
/*  77 */               prefix = prefixRecordParserCardExternal(context, account.substring(0, 6), storeOptions.getCardTender());
/*     */             }
/*     */           }
/*     */         
/*  81 */         } else if (!Util.isEwalletLpc(context, inputDto.getAccount())) {
/*  82 */           prefix = Util.getCardPrefix(context, ticket, cardPrefixDao, inputDto.getAccount(), storeOptions.getCardTender(), prefix);
/*     */         } else {
/*     */           
/*  85 */           prefix = Util.getCardPrefix(context, ticket, cardPrefixDao, inputDto.getAccount().substring(0, 6), storeOptions.getCardTender(), prefix);
/*     */         } 
/*     */ 
/*     */         
/*  89 */         validateFashionCard(prefix, storeOptions);
/*     */         
/*  91 */         if (ticket != null && (ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_VW) || ticket
/*  92 */           .getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_INSTITUTIONAL))) {
/*  93 */           String allowedPrefixes = storeOptions.getAllowedVWPrefixes();
/*  94 */           if (allowedPrefixes != null && !validPrefixForService(allowedPrefixes, inputDto.getAccount())) {
/*  95 */             ExceptionUtils.createBcException(context, "account", 11125);
/*     */           }
/*     */         } 
/*     */ 
/*     */         
/* 100 */         if (prefix != null) {
/* 101 */           context.put("cardPrefix", prefix);
/*     */         }
/*     */ 
/*     */ 
/*     */         
/* 106 */         if (ticket != null && ticket.getType().is(TransactionSubtypeLiverpool.CANCEL_TRANSACTION) && context
/* 107 */           .get("newPayment") != null && prefix != null)
/*     */         {
/* 109 */           PaymentTransactionLiverpool payment = (PaymentTransactionLiverpool)context.get("newPayment");
/* 110 */           payment.setEglobalCard(prefix.getEglobalCard().booleanValue());
/*     */ 
/*     */ 
/*     */           
/* 114 */           boolean isEGlobal = (prefix != null && prefix.isDebitCard() && payment.isEglobalCard());
/* 115 */           boolean isSale = (ticket != null && ticket.getAdditionalSubType().is(TransactionSubtype.SALE));
/* 116 */           boolean isReturn = (ticket != null && ticket.getAdditionalSubType().is(TransactionSubtype.RETURN));
/* 117 */           boolean isDebito = (prefix != null && prefix.isDebitCard());
/* 118 */           boolean isAllowedEglobal = false;
/* 119 */           boolean isAllowedProsa = false;
/* 120 */           String cardType = "cardPaymentCardType";
/* 121 */           boolean isAdquirienteEGlobal = (Util.getAdquiriente(prefix, cardType) == 1);
/* 122 */           boolean isAdquirienteProsa = (Util.getAdquiriente(prefix, cardType) == 2);
/* 123 */           if (isReturn && isDebito && prefix != null) {
/* 124 */             isAllowedEglobal = (storeOptions.getDevolucionesEglobalDebito() && isAdquirienteEGlobal);
/*     */             
/* 126 */             isAllowedProsa = (storeOptions.getDevolucionesProsaDebito() && isAdquirienteProsa);
/*     */           } 
/*     */           
/* 129 */           if (isDebito && ((isSale && !isEGlobal) || (isReturn && !isAllowedEglobal && !isAllowedProsa))) {
/* 130 */             throw BcBusinessExceptionFactory.create(11144);
/*     */           }
/* 132 */           if (isReturn && prefix != null && (isAdquirienteEGlobal || isAdquirienteProsa)) {
/* 133 */             throw BcBusinessExceptionFactory.create(11594);
/*     */           }
/*     */         }
/*     */       
/*     */       }
/*     */     
/*     */     }
/* 140 */     else if (cardAccount == null && !context.getBool("validateLpcMonedero", false)) {
/* 141 */       List fieldRequests = new ArrayList();
/* 142 */       FieldLiverpoolRequest fieldRequest = null;
/* 143 */       boolean isTrxSaleSelfcheckout = false;
/* 144 */       List activeDevice = new ArrayList();
/*     */       
/* 146 */       TransactionSubtype subtype = (TransactionSubtype)context.get("transactionSubtype");
/*     */       
/* 148 */       if (context.getBool("consulting", false)) {
/* 149 */         fieldRequest = new FieldLiverpoolRequest("cardConsulting", "alphanumeric", "account", "labelTitleCardConsulting");
/*     */       
/*     */       }
/* 152 */       else if (subtype != null && (subtype.is(TransactionSubtypeLiverpool.SALE_VW) || subtype
/* 153 */         .is(TransactionSubtypeLiverpool.SALE_MONEDERO_PROMASS))) {
/* 154 */         fieldRequest = new FieldLiverpoolRequest("walletSaleAccount", "alphanumeric", "account", "labelCardAccountTitle");
/*     */       
/*     */       }
/* 157 */       else if (subtype != null && subtype.is(TransactionSubtypeLiverpool.SALE_MONEDERO)) {
/* 158 */         activeDevice.add(EntryMethodData.MSR.toString());
/* 159 */         fieldRequest = new FieldLiverpoolRequest("walletSaleAccount", "alphanumeric", "account", "labelCardAccountTitle");
/*     */       }
/*     */       else {
/*     */         
/* 163 */         if (storeOptions.isPinpadHabilitado()) {
/* 164 */           activeDevice.add(EntryMethodData.PPAD.toString());
/*     */         }
/*     */         
/* 167 */         fieldRequest = new FieldLiverpoolRequest("cardPaymentAccount", "alphanumeric", "account", "labelCardAccountTitle");
/*     */ 
/*     */ 
/*     */         
/* 171 */         ITerminalDAO terminalDao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/*     */         
/* 173 */         String terminalType = (String)context.get("terminalType");
/* 174 */         isTrxSaleSelfcheckout = Util.isTrxSaleSelfCheckOut(context, ticket, terminalDao);
/*     */       } 
/*     */ 
/*     */       
/* 178 */       if (!isTrxSaleSelfcheckout) {
/*     */         
/* 180 */         activeDevice.add(EntryMethodData.MSR.toString());
/* 181 */         activeDevice.add(EntryMethodData.SCNR.toString());
/*     */       } 
/*     */       
/* 184 */       fieldRequest.putAdditionalInformation("activeDevice", activeDevice);
/*     */       
/* 186 */       fieldRequest.putAdditionalInformation("paymentAmount", context
/* 187 */           .get("paymentAmount"));
/* 188 */       fieldRequest.putAdditionalInformation("terminalCode", context
/* 189 */           .get("terminalCode"));
/* 190 */       fieldRequest.putAdditionalInformation("storeCode", context.get("storeCode"));
/* 191 */       fieldRequest.putAdditionalInformation("fingerPrintStatus", Boolean.valueOf(storeOptions.isDisableFingerPrint()));
/* 192 */       if (session != null) {
/* 193 */         session.addFieldRequest((FieldRequest)fieldRequest);
/* 194 */         throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*     */       } 
/* 196 */       fieldRequests.add(fieldRequest);
/* 197 */       throw new BcAdditionalDataRequiredException(fieldRequests);
/*     */     } 
/*     */ 
/*     */ 
/*     */     
/* 202 */     return null;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private boolean validPrefixForService(String allowedPrefixes, String cardNumber) {
/* 211 */     if (allowedPrefixes == null || allowedPrefixes.equals(""))
/* 212 */       return false; 
/* 213 */     String[] prefixes = allowedPrefixes.split(",");
/* 214 */     List validPrefixes = Arrays.asList(prefixes);
/* 215 */     for (int i = 0; i < validPrefixes.size(); i++) {
/* 216 */       String prefix = validPrefixes.get(i);
/* 217 */       if (cardNumber.startsWith(prefix))
/* 218 */         return true; 
/*     */     } 
/* 220 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private void validateFashionCard(LiverpoolCardPrefix prefix, StoreLiverpoolOptions storeOptions) {
/* 227 */     if (prefix != null && prefix
/* 228 */       .getPrefix() != null && prefix
/* 229 */       .getPrefix().startsWith(storeOptions.getFashionCardPrefix()) && 
/* 230 */       prefix.getBankLiverpool() != null) {
/* 231 */       prefix.getBankLiverpool().setBankDesc(storeOptions.getFashionCardDescription());
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   private LiverpoolCardPrefix prefixRecordParserCardExternal(Context context, String prefix, Integer idTenderCard) {
/* 238 */     LiverpoolCardPrefix cardPrefix = new LiverpoolCardPrefix();
/* 239 */     cardPrefix.setBankLiverpool(findBankLiverpool(context, new Integer(0)));
/* 240 */     cardPrefix.setPuntosMasterCard(Boolean.FALSE);
/* 241 */     cardPrefix.setPuntosBancomer(Boolean.FALSE);
/* 242 */     cardPrefix.setType(1);
/* 243 */     cardPrefix.setEglobalCard(Boolean.FALSE);
/* 244 */     cardPrefix.setEnabled(Boolean.TRUE);
/* 245 */     cardPrefix.setFloorLimit(new Integer(0));
/* 246 */     cardPrefix.setTipoBanco(new Integer(0));
/* 247 */     cardPrefix.setPrefix(prefix);
/* 248 */     cardPrefix.setConfigTenderStoreId(idTenderCard);
/*     */     
/* 250 */     return cardPrefix;
/*     */   }
/*     */   private BankLiverpool findBankLiverpool(Context context, Integer tenderCode) {
/* 253 */     BankLiverpool bankLiverpool = new BankLiverpool();
/*     */     
/* 255 */     if (getBC3Conf().getBankTenderSBB() != null) {
/* 256 */       TicketLiverpool ticketLiverpool = (TicketLiverpool)context.get("transaction");
/* 257 */       Iterator i = getBC3Conf().getBankTenderSBB().iterator();
/* 258 */       while (i.hasNext()) {
/* 259 */         BankSuburbia bank = i.next();
/* 260 */         if (tenderCode != null && bank.getTenderCode() == tenderCode.intValue()) {
/* 261 */           bankLiverpool.setBankDesc(bank.getDescription());
/* 262 */           int idBank = bank.getIdBank();
/* 263 */           bankLiverpool.setId(idBank);
/* 264 */           bankLiverpool.setPuntosBancomer(bank.isPuntosBancomer());
/* 265 */           bankLiverpool.setIdGsa(bank.getGsaId());
/* 266 */           String bankAfiliation = null;
/* 267 */           if (idBank == 4) {
/* 268 */             if (ticketLiverpool != null && ticketLiverpool.getMultiStoreConfig() != null) {
/* 269 */               bankAfiliation = ticketLiverpool.getMultiStoreConfig().getAmexAfil();
/*     */             } else {
/* 271 */               bankAfiliation = getBC3Conf().getAmexAfilKioscoSbb();
/*     */             }
/*     */           
/* 274 */           } else if (ticketLiverpool != null && ticketLiverpool.getMultiStoreConfig() != null) {
/* 275 */             bankAfiliation = ticketLiverpool.getMultiStoreConfig().getBbvaAfil();
/*     */           } else {
/* 277 */             bankAfiliation = getBC3Conf().getBancomerAfilKioscoSbb();
/*     */           } 
/*     */           
/* 280 */           logger.debug("bankAfiliationSelectedLvp: " + bankAfiliation);
/* 281 */           bankLiverpool.setBankAfiliation(bankAfiliation);
/*     */           break;
/*     */         } 
/*     */       } 
/*     */     } 
/* 286 */     return bankLiverpool;
/*     */   }
/*     */   
/*     */   private BC3Configuration getBC3Conf() {
/* 290 */     return ((XMLBC3Configurator)ConfiguratorHelperGSA.getInstance()
/* 291 */       .getConfig("BC3CONF")).bc3Configuration;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\card\GetCardPrefixLiverpoolRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */