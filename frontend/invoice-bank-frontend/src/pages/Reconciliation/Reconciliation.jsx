import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import {
  Box,
  Button,
  Paper,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Chip,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
} from '@mui/material'
import { Sync as SyncIcon } from '@mui/icons-material'
import { api } from '../../api/axios'
import { useState } from 'react'

export default function Reconciliation() {
  const [selectedTransaction, setSelectedTransaction] = useState(null)
  const [matchDialog, setMatchDialog] = useState(false)
  const [invoiceId, setInvoiceId] = useState('')
  const queryClient = useQueryClient()

  const { data: unmatched = [] } = useQuery({
    queryKey: ['unmatched-transactions'],
    queryFn: async () => {
      const response = await api.get('/bank-transactions/unmatched')
      return response.data.data
    },
  })

  const autoMatchMutation = useMutation({
    mutationFn: () => api.post('/reconciliation/auto-match'),
    onSuccess: () => {
      queryClient.invalidateQueries(['unmatched-transactions'])
      queryClient.invalidateQueries(['bank-transactions'])
    },
  })

  const manualMatchMutation = useMutation({
    mutationFn: ({ transactionId, invoiceId }) => api.post('/reconciliation/manual-match', null, {
      params: { transactionId, invoiceId },
    }),
    onSuccess: () => {
      queryClient.invalidateQueries(['unmatched-transactions'])
      queryClient.invalidateQueries(['bank-transactions'])
      setMatchDialog(false)
    },
  })

  const ignoreMutation = useMutation({
    mutationFn: (transactionId) => api.post('/reconciliation/ignore', null, {
      params: { transactionId },
    }),
    onSuccess: () => {
      queryClient.invalidateQueries(['unmatched-transactions'])
    },
  })

  return (
    <div>
      <Box display="flex" justifyContent="space-between" alignItems="center" mb={2}>
        <h2>Reconciliation</h2>
        <Button
          variant="contained"
          startIcon={<SyncIcon />}
          onClick={() => autoMatchMutation.mutate()}
        >
          Auto Match
        </Button>
      </Box>

      <TableContainer component={Paper}>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell>Date</TableCell>
              <TableCell>Description</TableCell>
              <TableCell>Reference</TableCell>
              <TableCell>Amount</TableCell>
              <TableCell>Actions</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {unmatched.map((transaction) => (
              <TableRow key={transaction.id}>
                <TableCell>{transaction.transactionDate}</TableCell>
                <TableCell>{transaction.description}</TableCell>
                <TableCell>{transaction.reference}</TableCell>
                <TableCell>${transaction.amount}</TableCell>
                <TableCell>
                  <Button
                    size="small"
                    onClick={() => {
                      setSelectedTransaction(transaction)
                      setMatchDialog(true)
                    }}
                  >
                    Match
                  </Button>
                  <Button
                    size="small"
                    color="warning"
                    onClick={() => ignoreMutation.mutate(transaction.id)}
                  >
                    Ignore
                  </Button>
                </TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>

      <Dialog open={matchDialog} onClose={() => setMatchDialog(false)}>
        <DialogTitle>Manual Match</DialogTitle>
        <DialogContent>
          <TextField
            fullWidth
            margin="normal"
            label="Invoice ID"
            type="number"
            value={invoiceId}
            onChange={(e) => setInvoiceId(e.target.value)}
          />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setMatchDialog(false)}>Cancel</Button>
          <Button
            variant="contained"
            onClick={() => manualMatchMutation.mutate({
              transactionId: selectedTransaction?.id,
              invoiceId: parseInt(invoiceId),
            })}
          >
            Match
          </Button>
        </DialogActions>
      </Dialog>
    </div>
  )
}

